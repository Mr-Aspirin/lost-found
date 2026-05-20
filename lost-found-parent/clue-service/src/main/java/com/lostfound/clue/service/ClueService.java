package com.lostfound.clue.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lostfound.clue.dto.ClueCreateRequest;
import com.lostfound.clue.dto.ClueCreatedEvent;
import com.lostfound.clue.dto.CluePublishedEvent;
import com.lostfound.clue.dto.ClueQueryRequest;
import com.lostfound.clue.dto.ClueResponse;
import com.lostfound.clue.dto.ClueStatusUpdateRequest;
import com.lostfound.clue.dto.PageResponse;
import com.lostfound.clue.entity.Clue;
import com.lostfound.clue.entity.ClueLike;
import com.lostfound.clue.exception.ApiException;
import com.lostfound.clue.integration.UserProfileClient;
import com.lostfound.clue.messaging.ClueEventPublisher;
import com.lostfound.clue.mapper.ClueLikeMapper;
import com.lostfound.clue.mapper.ClueMapper;
import com.lostfound.clue.security.AuthenticatedUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ClueService {

    private static final Set<String> ALLOWED_TYPES = Set.of("LOST", "FOUND", "SEEN", "LEAD", "INFO");
    private static final Set<String> ALLOWED_STATUS = Set.of("PENDING", "PUBLISHED", "REJECTED", "RESOLVED", "EXPIRED");
    private static final Map<String, Set<String>> STATUS_TRANSITIONS = Map.of(
            "PENDING", Set.of("PUBLISHED", "REJECTED", "EXPIRED"),
            "PUBLISHED", Set.of("RESOLVED", "EXPIRED"),
            "REJECTED", Set.of(),
            "RESOLVED", Set.of(),
            "EXPIRED", Set.of()
    );

    private final ClueMapper clueMapper;
    private final ClueLikeMapper clueLikeMapper;
    private final ClueEventPublisher clueEventPublisher;
    private final UserProfileClient userProfileClient;

    public ClueService(
            ClueMapper clueMapper,
            ClueLikeMapper clueLikeMapper,
            ClueEventPublisher clueEventPublisher,
            UserProfileClient userProfileClient
    ) {
        this.clueMapper = clueMapper;
        this.clueLikeMapper = clueLikeMapper;
        this.clueEventPublisher = clueEventPublisher;
        this.userProfileClient = userProfileClient;
    }

    @Transactional
    public ClueResponse create(AuthenticatedUser user, ClueCreateRequest request) {
        String clueType = normalizeUpper(request.getClueType());
        if (!ALLOWED_TYPES.contains(clueType)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "不支持的线索类型");
        }

        LocalDateTime now = LocalDateTime.now();
        Clue clue = new Clue();
        clue.setUserId(user.userId());
        clue.setTitle(normalize(request.getTitle()));
        clue.setClueType(clueType);
        clue.setCategory(normalize(request.getCategory()));
        clue.setLocation(normalize(request.getLocation()));
        clue.setDescription(normalize(request.getDescription()));
        clue.setTags(normalizeNullable(request.getTags()));
        clue.setStatus("PENDING");
        clue.setLikeCount(0);
        clue.setCreatedAt(now);
        clue.setUpdatedAt(now);
        clueMapper.insert(clue);
        clueEventPublisher.publishClueCreated(toCreatedEvent(clue));
        return toResponse(clue);
    }

    public PageResponse<ClueResponse> page(ClueQueryRequest query) {
        Page<Clue> page = new Page<>(Math.max(query.page(), 1), normalizePageSize(query.size()));
        LambdaQueryWrapper<Clue> wrapper = buildQuery(query);
        wrapper.orderByDesc(Clue::getCreatedAt);
        Page<Clue> result = clueMapper.selectPage(page, wrapper);
        return toPageResponse(result);
    }

    public PageResponse<ClueResponse> pageMine(Long userId, long page, long size) {
        Page<Clue> pager = new Page<>(Math.max(page, 1), normalizePageSize(size));
        LambdaQueryWrapper<Clue> wrapper = new LambdaQueryWrapper<Clue>()
                .eq(Clue::getUserId, userId)
                .orderByDesc(Clue::getCreatedAt);
        Page<Clue> result = clueMapper.selectPage(pager, wrapper);
        return toPageResponse(result);
    }

    public ClueResponse getById(Long id) {
        return toResponse(requireClue(id));
    }

    public ClueResponse getRawById(Long id) {
        return toResponse(requireClue(id));
    }

    @Transactional
    public ClueResponse like(Long clueId, Long userId) {
        Clue clue = requireClue(clueId);
        long count = clueLikeMapper.selectCount(new LambdaQueryWrapper<ClueLike>()
                .eq(ClueLike::getClueId, clueId)
                .eq(ClueLike::getUserId, userId));
        if (count > 0) {
            throw new ApiException(HttpStatus.CONFLICT, "不能重复点赞");
        }

        ClueLike like = new ClueLike();
        like.setClueId(clueId);
        like.setUserId(userId);
        like.setCreatedAt(LocalDateTime.now());
        clueLikeMapper.insert(like);

        clue.setLikeCount(clue.getLikeCount() + 1);
        clue.setUpdatedAt(LocalDateTime.now());
        clueMapper.updateById(clue);
        return toResponse(clue);
    }

    @Transactional
    public ClueResponse updateStatus(Long clueId, ClueStatusUpdateRequest request, AuthenticatedUser user) {
        Clue clue = requireClue(clueId);
        String targetStatus = normalizeUpper(request.getStatus());
        if (!ALLOWED_STATUS.contains(targetStatus)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "不支持的线索状态");
        }
        if (!canUpdateStatus(clue, targetStatus, user)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "当前用户无权执行该状态变更");
        }

        Set<String> nextStatus = STATUS_TRANSITIONS.getOrDefault(clue.getStatus(), Set.of());
        if (!nextStatus.contains(targetStatus)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "当前状态不允许流转到目标状态");
        }

        clue.setStatus(targetStatus);
        clue.setUpdatedAt(LocalDateTime.now());
        clueMapper.updateById(clue);
        if ("PUBLISHED".equals(targetStatus)) {
            clueEventPublisher.publishCluePublished(toPublishedEvent(clue));
        }
        return toResponse(clue);
    }

    private boolean canUpdateStatus(Clue clue, String targetStatus, AuthenticatedUser user) {
        if ("RESOLVED".equals(targetStatus) && clue.getUserId().equals(user.userId())) {
            return true;
        }
        return user.isAdmin();
    }

    private LambdaQueryWrapper<Clue> buildQuery(ClueQueryRequest query) {
        LambdaQueryWrapper<Clue> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.keyword())) {
            String keyword = query.keyword().trim();
            wrapper.and(item -> item.like(Clue::getTitle, keyword)
                    .or()
                    .like(Clue::getDescription, keyword)
                    .or()
                    .like(Clue::getTags, keyword));
        }
        if (StringUtils.hasText(query.location())) {
            wrapper.like(Clue::getLocation, query.location().trim());
        }
        if (StringUtils.hasText(query.clueType())) {
            wrapper.eq(Clue::getClueType, normalizeUpper(query.clueType()));
        }
        if (StringUtils.hasText(query.category())) {
            wrapper.eq(Clue::getCategory, query.category().trim());
        }
        if (StringUtils.hasText(query.status())) {
            wrapper.eq(Clue::getStatus, normalizeUpper(query.status()));
        } else {
            wrapper.eq(Clue::getStatus, "PUBLISHED");
        }
        return wrapper;
    }

    private Clue requireClue(Long clueId) {
        Clue clue = clueMapper.selectById(clueId);
        if (clue == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "线索不存在");
        }
        return clue;
    }

    private PageResponse<ClueResponse> toPageResponse(Page<Clue> page) {
        PageResponse<ClueResponse> response = new PageResponse<>();
        response.setPage(page.getCurrent());
        response.setSize(page.getSize());
        response.setTotal(page.getTotal());
        response.setTotalPages(page.getPages());
        response.setRecords(page.getRecords().stream().map(this::toResponse).toList());
        return response;
    }

    private ClueResponse toResponse(Clue clue) {
        ClueResponse response = new ClueResponse();
        response.setId(clue.getId());
        response.setUserId(clue.getUserId());
        response.setUserNickname(resolveUserNickname(clue.getUserId()));
        response.setTitle(clue.getTitle());
        response.setClueType(clue.getClueType());
        response.setCategory(clue.getCategory());
        response.setLocation(clue.getLocation());
        response.setDescription(clue.getDescription());
        response.setTags(clue.getTags());
        response.setStatus(clue.getStatus());
        response.setLikeCount(clue.getLikeCount());
        response.setCreatedAt(clue.getCreatedAt());
        response.setUpdatedAt(clue.getUpdatedAt());
        return response;
    }

    private String resolveUserNickname(Long userId) {
        try {
            UserProfileClient.UserProfileEnvelope envelope = userProfileClient.getById(userId);
            UserProfileClient.UserProfile user = envelope == null ? null : envelope.getData();
            if (user != null && StringUtils.hasText(user.getNickname())) {
                return user.getNickname();
            }
        } catch (Exception ignored) {
        }
        return "#" + userId;
    }

    private ClueCreatedEvent toCreatedEvent(Clue clue) {
        ClueCreatedEvent event = new ClueCreatedEvent();
        event.setClueId(clue.getId());
        event.setUserId(clue.getUserId());
        event.setTitle(clue.getTitle());
        event.setClueType(clue.getClueType());
        event.setCategory(clue.getCategory());
        event.setLocation(clue.getLocation());
        event.setDescription(clue.getDescription());
        event.setTags(clue.getTags());
        event.setStatus(clue.getStatus());
        event.setCreatedAt(clue.getCreatedAt());
        return event;
    }

    private CluePublishedEvent toPublishedEvent(Clue clue) {
        CluePublishedEvent event = new CluePublishedEvent();
        event.setClueId(clue.getId());
        event.setUserId(clue.getUserId());
        event.setTitle(clue.getTitle());
        event.setClueType(clue.getClueType());
        event.setCategory(clue.getCategory());
        event.setLocation(clue.getLocation());
        event.setDescription(clue.getDescription());
        event.setTags(clue.getTags());
        event.setStatus(clue.getStatus());
        event.setPublishedAt(LocalDateTime.now());
        return event;
    }

    private long normalizePageSize(long size) {
        return Math.min(Math.max(size, 1), 50);
    }

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }

    private String normalizeNullable(String value) {
        String normalized = normalize(value);
        return StringUtils.hasText(normalized) ? normalized : null;
    }

    private String normalizeUpper(String value) {
        String normalized = normalize(value).toUpperCase();
        if ("INFO".equals(normalized)) {
            return "LEAD";
        }
        return normalized;
    }
}
