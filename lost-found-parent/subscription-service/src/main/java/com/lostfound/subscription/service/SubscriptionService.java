package com.lostfound.subscription.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lostfound.subscription.dto.CluePublishedEvent;
import com.lostfound.subscription.dto.PageResponse;
import com.lostfound.subscription.dto.SubscriptionCreateRequest;
import com.lostfound.subscription.dto.SubscriptionMatchResponse;
import com.lostfound.subscription.dto.SubscriptionResponse;
import com.lostfound.subscription.entity.Subscription;
import com.lostfound.subscription.entity.SubscriptionMatchRecord;
import com.lostfound.subscription.exception.ApiException;
import com.lostfound.subscription.feign.NotificationServiceClient;
import com.lostfound.subscription.feign.payload.NotificationCreateFeignRequest;
import com.lostfound.subscription.mapper.SubscriptionMapper;
import com.lostfound.subscription.mapper.SubscriptionMatchRecordMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class SubscriptionService {

    private static final String INTERNAL_TOKEN = "lost-found-internal";
    private static final Map<String, String> MATCHED_FIELD_LABELS = createMatchedFieldLabels();

    private final SubscriptionMapper subscriptionMapper;
    private final SubscriptionMatchRecordMapper subscriptionMatchRecordMapper;
    private final NotificationServiceClient notificationServiceClient;

    public SubscriptionService(
            SubscriptionMapper subscriptionMapper,
            SubscriptionMatchRecordMapper subscriptionMatchRecordMapper,
            NotificationServiceClient notificationServiceClient
    ) {
        this.subscriptionMapper = subscriptionMapper;
        this.subscriptionMatchRecordMapper = subscriptionMatchRecordMapper;
        this.notificationServiceClient = notificationServiceClient;
    }

    @Transactional
    public SubscriptionResponse create(Long userId, SubscriptionCreateRequest request) {
        String keyword = normalizeNullable(request.getKeyword());
        String location = normalizeNullable(request.getLocation());
        String category = normalizeNullable(request.getCategory());
        if (!StringUtils.hasText(keyword) && !StringUtils.hasText(location) && !StringUtils.hasText(category)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "关键词、地点、分类至少填写一项");
        }

        Subscription subscription = new Subscription();
        subscription.setUserId(userId);
        subscription.setKeyword(keyword);
        subscription.setLocation(location);
        subscription.setCategory(category);
        subscription.setCreatedAt(LocalDateTime.now());
        subscription.setUpdatedAt(LocalDateTime.now());
        subscriptionMapper.insert(subscription);
        return toResponse(subscription);
    }

    public PageResponse<SubscriptionResponse> pageMine(Long userId, long page, long size) {
        Page<Subscription> pager = new Page<>(Math.max(page, 1), normalizePageSize(size));
        LambdaQueryWrapper<Subscription> wrapper = new LambdaQueryWrapper<Subscription>()
                .eq(Subscription::getUserId, userId)
                .orderByDesc(Subscription::getCreatedAt);
        return toPageResponse(subscriptionMapper.selectPage(pager, wrapper));
    }

    @Transactional
    public void delete(Long userId, Long subscriptionId) {
        Subscription subscription = subscriptionMapper.selectById(subscriptionId);
        if (subscription == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "订阅不存在");
        }
        if (!subscription.getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "无权删除该订阅");
        }
        subscriptionMapper.deleteById(subscriptionId);
    }

    public PageResponse<SubscriptionMatchResponse> pageMatches(Long userId, long page, long size) {
        Page<SubscriptionMatchRecord> pager = new Page<>(Math.max(page, 1), normalizePageSize(size));
        LambdaQueryWrapper<SubscriptionMatchRecord> wrapper = new LambdaQueryWrapper<SubscriptionMatchRecord>()
                .eq(SubscriptionMatchRecord::getUserId, userId)
                .orderByDesc(SubscriptionMatchRecord::getCreatedAt);
        Page<SubscriptionMatchRecord> result = subscriptionMatchRecordMapper.selectPage(pager, wrapper);
        PageResponse<SubscriptionMatchResponse> response = new PageResponse<>();
        response.setPage(result.getCurrent());
        response.setSize(result.getSize());
        response.setTotal(result.getTotal());
        response.setTotalPages(result.getPages());
        response.setRecords(result.getRecords().stream().map(this::toMatchResponse).toList());
        return response;
    }

    @Transactional
    public void handlePublishedClue(CluePublishedEvent event) {
        List<Subscription> subscriptions = subscriptionMapper.selectList(new LambdaQueryWrapper<Subscription>()
                .orderByAsc(Subscription::getId));
        List<NotificationCreateFeignRequest> notificationRequests = new ArrayList<>();

        for (Subscription subscription : subscriptions) {
            Set<String> matchedFields = matchFields(subscription, event);
            if (matchedFields.isEmpty()) {
                continue;
            }

            long existingCount = subscriptionMatchRecordMapper.selectCount(new LambdaQueryWrapper<SubscriptionMatchRecord>()
                    .eq(SubscriptionMatchRecord::getSubscriptionId, subscription.getId())
                    .eq(SubscriptionMatchRecord::getClueId, event.getClueId()));
            if (existingCount > 0) {
                continue;
            }

            SubscriptionMatchRecord record = new SubscriptionMatchRecord();
            record.setSubscriptionId(subscription.getId());
            record.setUserId(subscription.getUserId());
            record.setClueId(event.getClueId());
            record.setClueTitle(event.getTitle());
            record.setClueType(event.getClueType());
            record.setCategory(event.getCategory());
            record.setLocation(event.getLocation());
            record.setMatchedFields(String.join(",", matchedFields));
            record.setNotificationCreated(0);
            record.setCreatedAt(LocalDateTime.now());
            subscriptionMatchRecordMapper.insert(record);

            NotificationCreateFeignRequest notification = new NotificationCreateFeignRequest();
            notification.setUserId(subscription.getUserId());
            notification.setType("SUBSCRIPTION_MATCH");
            notification.setTitle("订阅线索匹配提醒");
            notification.setContent(buildNotificationContent(event, matchedFields));
            notification.setRelatedClueId(event.getClueId());
            notificationRequests.add(notification);

            record.setNotificationCreated(1);
            subscriptionMatchRecordMapper.updateById(record);
        }

        if (!notificationRequests.isEmpty()) {
            var response = notificationServiceClient.createBatch(notificationRequests, INTERNAL_TOKEN);
            if (response == null || !response.isSuccess()) {
                throw new ApiException(HttpStatus.BAD_GATEWAY, "调用通知服务批量创建通知失败");
            }
        }
    }

    private Set<String> matchFields(Subscription subscription, CluePublishedEvent event) {
        Set<String> matchedFields = new LinkedHashSet<>();
        if (containsIgnoreCase(event.getTitle(), subscription.getKeyword())
                || containsIgnoreCase(event.getDescription(), subscription.getKeyword())
                || containsIgnoreCase(event.getTags(), subscription.getKeyword())) {
            matchedFields.add("keyword");
        }
        if (containsIgnoreCase(event.getLocation(), subscription.getLocation())) {
            matchedFields.add("location");
        }
        if (equalsIgnoreCase(event.getCategory(), subscription.getCategory())) {
            matchedFields.add("category");
        }
        return matchedFields;
    }

    private String buildNotificationContent(CluePublishedEvent event, Set<String> matchedFields) {
        return "线索《" + event.getTitle() + "》已发布，匹配到你的订阅条件: " + joinMatchedFieldLabels(matchedFields);
    }

    private String joinMatchedFieldLabels(Set<String> matchedFields) {
        return matchedFields.stream()
                .map(field -> MATCHED_FIELD_LABELS.getOrDefault(field, field))
                .reduce((left, right) -> left + "、" + right)
                .orElse("");
    }

    private boolean containsIgnoreCase(String source, String target) {
        if (!StringUtils.hasText(source) || !StringUtils.hasText(target)) {
            return false;
        }
        return source.toLowerCase(Locale.ROOT).contains(target.trim().toLowerCase(Locale.ROOT));
    }

    private boolean equalsIgnoreCase(String left, String right) {
        if (!StringUtils.hasText(left) || !StringUtils.hasText(right)) {
            return false;
        }
        return left.trim().equalsIgnoreCase(right.trim());
    }

    private PageResponse<SubscriptionResponse> toPageResponse(Page<Subscription> page) {
        PageResponse<SubscriptionResponse> response = new PageResponse<>();
        response.setPage(page.getCurrent());
        response.setSize(page.getSize());
        response.setTotal(page.getTotal());
        response.setTotalPages(page.getPages());
        response.setRecords(page.getRecords().stream().map(this::toResponse).toList());
        return response;
    }

    private SubscriptionResponse toResponse(Subscription subscription) {
        SubscriptionResponse response = new SubscriptionResponse();
        response.setId(subscription.getId());
        response.setUserId(subscription.getUserId());
        response.setKeyword(subscription.getKeyword());
        response.setLocation(subscription.getLocation());
        response.setCategory(subscription.getCategory());
        response.setCreatedAt(subscription.getCreatedAt());
        response.setUpdatedAt(subscription.getUpdatedAt());
        return response;
    }

    private SubscriptionMatchResponse toMatchResponse(SubscriptionMatchRecord record) {
        SubscriptionMatchResponse response = new SubscriptionMatchResponse();
        response.setId(record.getId());
        response.setSubscriptionId(record.getSubscriptionId());
        response.setUserId(record.getUserId());
        response.setClueId(record.getClueId());
        response.setClueTitle(record.getClueTitle());
        response.setClueType(record.getClueType());
        response.setCategory(record.getCategory());
        response.setLocation(record.getLocation());
        response.setMatchedFields(record.getMatchedFields());
        response.setCreatedAt(record.getCreatedAt());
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

    private static Map<String, String> createMatchedFieldLabels() {
        Map<String, String> labels = new HashMap<>();
        labels.put("keyword", "关键词");
        labels.put("location", "地点");
        labels.put("category", "分类");
        return labels;
    }
}
