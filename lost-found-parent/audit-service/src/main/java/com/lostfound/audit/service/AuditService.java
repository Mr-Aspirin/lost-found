package com.lostfound.audit.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lostfound.audit.dto.AuditActionRequest;
import com.lostfound.audit.dto.AuditRecordResponse;
import com.lostfound.audit.dto.ClueCreatedEvent;
import com.lostfound.audit.dto.PageResponse;
import com.lostfound.audit.entity.AuditRecord;
import com.lostfound.audit.entity.SensitiveWord;
import com.lostfound.audit.exception.ApiException;
import com.lostfound.audit.feign.ClueServiceClient;
import com.lostfound.audit.feign.NotificationServiceClient;
import com.lostfound.audit.feign.payload.ClueStatusUpdateFeignRequest;
import com.lostfound.audit.mapper.AuditRecordMapper;
import com.lostfound.audit.mapper.SensitiveWordMapper;
import com.lostfound.audit.feign.payload.NotificationCreateFeignRequest;
import com.lostfound.audit.security.AuthenticatedUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
public class AuditService {

    private static final String INTERNAL_TOKEN = "lost-found-internal";

    private final AuditRecordMapper auditRecordMapper;
    private final SensitiveWordMapper sensitiveWordMapper;
    private final ClueServiceClient clueServiceClient;
    private final NotificationServiceClient notificationServiceClient;

    public AuditService(
            AuditRecordMapper auditRecordMapper,
            SensitiveWordMapper sensitiveWordMapper,
            ClueServiceClient clueServiceClient,
            NotificationServiceClient notificationServiceClient
    ) {
        this.auditRecordMapper = auditRecordMapper;
        this.sensitiveWordMapper = sensitiveWordMapper;
        this.clueServiceClient = clueServiceClient;
        this.notificationServiceClient = notificationServiceClient;
    }

    @Transactional
    public void createOrRefreshPendingRecord(ClueCreatedEvent event) {
        AuditRecord existing = auditRecordMapper.selectOne(new LambdaQueryWrapper<AuditRecord>()
                .eq(AuditRecord::getClueId, event.getClueId())
                .last("LIMIT 1"));

        LocalDateTime now = LocalDateTime.now();
        AuditRecord record = existing == null ? new AuditRecord() : existing;
        record.setClueId(event.getClueId());
        record.setSubmitterUserId(event.getUserId());
        record.setTitle(event.getTitle());
        record.setClueType(event.getClueType());
        record.setCategory(event.getCategory());
        record.setLocation(event.getLocation());
        record.setDescription(event.getDescription());
        record.setTags(event.getTags());
        record.setCurrentStatus(normalizeStatus(event.getStatus(), "PENDING"));
        record.setAuditStatus("PENDING");
        record.setAuditReason(null);
        record.setAuditorUserId(null);
        record.setAuditedAt(null);
        record.setUpdatedAt(now);
        if (existing == null) {
            record.setCreatedAt(now);
        }

        List<String> hits = detectSensitiveWords(event.getTitle(), event.getDescription(), event.getTags());
        record.setSensitiveHitWords(hits.isEmpty() ? null : String.join(",", hits));

        if (existing == null) {
            auditRecordMapper.insert(record);
        } else {
            auditRecordMapper.updateById(record);
        }
    }

    public PageResponse<AuditRecordResponse> pagePending(long page, long size) {
        Page<AuditRecord> pager = new Page<>(Math.max(page, 1), normalizePageSize(size));
        LambdaQueryWrapper<AuditRecord> wrapper = new LambdaQueryWrapper<AuditRecord>()
                .eq(AuditRecord::getAuditStatus, "PENDING")
                .eq(AuditRecord::getCurrentStatus, "PENDING")
                .orderByAsc(AuditRecord::getCreatedAt);
        return toPageResponse(auditRecordMapper.selectPage(pager, wrapper));
    }

    public PageResponse<AuditRecordResponse> pageRecords(long page, long size, String status) {
        Page<AuditRecord> pager = new Page<>(Math.max(page, 1), normalizePageSize(size));
        LambdaQueryWrapper<AuditRecord> wrapper = new LambdaQueryWrapper<AuditRecord>()
                .orderByDesc(AuditRecord::getUpdatedAt);
        if (StringUtils.hasText(status)) {
            wrapper.eq(AuditRecord::getAuditStatus, status.trim().toUpperCase(Locale.ROOT));
        }
        return toPageResponse(auditRecordMapper.selectPage(pager, wrapper));
    }

    @Transactional
    public AuditRecordResponse approve(Long clueId, AuditActionRequest request, AuthenticatedUser auditor) {
        AuditRecord record = requirePendingRecord(clueId);
        String requestedReason = normalizeNullable(request == null ? null : request.getReason());
        String sensitiveReason = buildSensitiveReason(record.getSensitiveHitWords());
        String finalReason = mergeReason(sensitiveReason, requestedReason);
        updateClueStatus(clueId, "PUBLISHED", auditor);

        record.setCurrentStatus("PUBLISHED");
        record.setAuditStatus("APPROVED");
        record.setAuditReason(finalReason);
        record.setAuditorUserId(auditor.userId());
        record.setAuditedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        auditRecordMapper.updateById(record);
        createAuditNotification(record, "APPROVED");
        return toResponse(record);
    }

    @Transactional
    public AuditRecordResponse reject(Long clueId, AuditActionRequest request, AuthenticatedUser auditor) {
        AuditRecord record = requirePendingRecord(clueId);
        String requestedReason = normalizeNullable(request == null ? null : request.getReason());
        String sensitiveReason = buildSensitiveReason(record.getSensitiveHitWords());
        String finalReason = mergeReason(sensitiveReason, requestedReason);
        if (!StringUtils.hasText(finalReason)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "驳回时请填写审核原因");
        }
        updateClueStatus(clueId, "REJECTED", auditor);

        record.setCurrentStatus("REJECTED");
        record.setAuditStatus("REJECTED");
        record.setAuditReason(finalReason);
        record.setAuditorUserId(auditor.userId());
        record.setAuditedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        auditRecordMapper.updateById(record);
        createAuditNotification(record, "REJECTED");
        return toResponse(record);
    }

    private void updateClueStatus(Long clueId, String status, AuthenticatedUser auditor) {
        var response = clueServiceClient.updateStatus(
                clueId,
                new ClueStatusUpdateFeignRequest(status),
                String.valueOf(auditor.userId()),
                safe(auditor.username()),
                safe(auditor.nickname()),
                String.join(",", auditor.roles())
        );
        if (response == null || !response.isSuccess() || response.getData() == null) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "调用线索服务更新状态失败");
        }
    }

    private AuditRecord requirePendingRecord(Long clueId) {
        AuditRecord record = auditRecordMapper.selectOne(new LambdaQueryWrapper<AuditRecord>()
                .eq(AuditRecord::getClueId, clueId)
                .last("LIMIT 1"));
        if (record == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "审核记录不存在");
        }
        if (!Objects.equals(record.getAuditStatus(), "PENDING")) {
            throw new ApiException(HttpStatus.CONFLICT, "该线索已审核，不能重复处理");
        }
        return record;
    }

    private List<String> detectSensitiveWords(String... texts) {
        List<SensitiveWord> enabledWords = sensitiveWordMapper.selectList(new LambdaQueryWrapper<SensitiveWord>()
                .eq(SensitiveWord::getEnabled, 1)
                .orderByAsc(SensitiveWord::getId));
        String merged = String.join(" ", List.of(texts).stream().filter(Objects::nonNull).toList());
        if (!StringUtils.hasText(merged)) {
            return List.of();
        }
        return enabledWords.stream()
                .map(SensitiveWord::getWord)
                .filter(StringUtils::hasText)
                .filter(word -> merged.contains(word))
                .toList();
    }

    private PageResponse<AuditRecordResponse> toPageResponse(Page<AuditRecord> page) {
        PageResponse<AuditRecordResponse> response = new PageResponse<>();
        response.setPage(page.getCurrent());
        response.setSize(page.getSize());
        response.setTotal(page.getTotal());
        response.setTotalPages(page.getPages());
        response.setRecords(page.getRecords().stream().map(this::toResponse).toList());
        return response;
    }

    private AuditRecordResponse toResponse(AuditRecord record) {
        AuditRecordResponse response = new AuditRecordResponse();
        response.setId(record.getId());
        response.setClueId(record.getClueId());
        response.setSubmitterUserId(record.getSubmitterUserId());
        response.setTitle(record.getTitle());
        response.setClueType(record.getClueType());
        response.setCategory(record.getCategory());
        response.setLocation(record.getLocation());
        response.setDescription(record.getDescription());
        response.setTags(record.getTags());
        response.setCurrentStatus(record.getCurrentStatus());
        response.setAuditStatus(record.getAuditStatus());
        response.setAuditReason(record.getAuditReason());
        response.setAuditorUserId(record.getAuditorUserId());
        response.setSensitiveHitWords(record.getSensitiveHitWords());
        response.setCreatedAt(record.getCreatedAt());
        response.setUpdatedAt(record.getUpdatedAt());
        response.setAuditedAt(record.getAuditedAt());
        return response;
    }

    private long normalizePageSize(long size) {
        return Math.min(Math.max(size, 1), 50);
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return StringUtils.hasText(normalized) ? normalized : null;
    }

    private String normalizeStatus(String value, String defaultValue) {
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private String buildSensitiveReason(String sensitiveHitWords) {
        if (!StringUtils.hasText(sensitiveHitWords)) {
            return null;
        }
        return "命中敏感词: " + sensitiveHitWords;
    }

    private String mergeReason(String first, String second) {
        if (StringUtils.hasText(first) && StringUtils.hasText(second)) {
            return first + "; " + second;
        }
        return StringUtils.hasText(first) ? first : second;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private void createAuditNotification(AuditRecord record, String auditStatus) {
        NotificationCreateFeignRequest request = new NotificationCreateFeignRequest();
        request.setUserId(record.getSubmitterUserId());
        request.setType("AUDIT_RESULT");
        request.setTitle("线索审核结果通知");
        request.setContent(buildAuditNotificationContent(record, auditStatus));
        request.setRelatedClueId(record.getClueId());
        var response = notificationServiceClient.create(request, INTERNAL_TOKEN);
        if (response == null || !response.isSuccess()) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "调用通知服务创建审核通知失败");
        }
    }

    private String buildAuditNotificationContent(AuditRecord record, String auditStatus) {
        String statusText = "APPROVED".equals(auditStatus) ? "审核通过" : "审核驳回";
        if (StringUtils.hasText(record.getAuditReason())) {
            return "你发布的线索《" + record.getTitle() + "》已" + statusText + "，原因: " + record.getAuditReason();
        }
        return "你发布的线索《" + record.getTitle() + "》已" + statusText;
    }
}
