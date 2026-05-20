package com.lostfound.notification.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lostfound.notification.dto.NotificationCreateRequest;
import com.lostfound.notification.dto.NotificationResponse;
import com.lostfound.notification.dto.PageResponse;
import com.lostfound.notification.entity.Notification;
import com.lostfound.notification.exception.ApiException;
import com.lostfound.notification.mapper.NotificationMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationMapper notificationMapper;

    public NotificationService(NotificationMapper notificationMapper) {
        this.notificationMapper = notificationMapper;
    }

    public PageResponse<NotificationResponse> pageUserNotifications(Long userId, long page, long size) {
        Page<Notification> pager = new Page<>(Math.max(page, 1), normalizePageSize(size));
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .orderByDesc(Notification::getCreatedAt);
        return toPageResponse(notificationMapper.selectPage(pager, wrapper));
    }

    public long countUnread(Long userId) {
        return notificationMapper.selectCount(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getReadStatus, 0));
    }

    @Transactional
    public NotificationResponse create(NotificationCreateRequest request) {
        Notification notification = new Notification();
        notification.setUserId(request.getUserId());
        notification.setType(normalizeRequired(request.getType(), "通知类型不能为空"));
        notification.setTitle(normalizeRequired(request.getTitle(), "通知标题不能为空"));
        notification.setContent(normalizeRequired(request.getContent(), "通知内容不能为空"));
        notification.setRelatedClueId(request.getRelatedClueId());
        notification.setReadStatus(0);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setReadAt(null);
        notificationMapper.insert(notification);
        return toResponse(notification);
    }

    @Transactional
    public void createBatch(List<NotificationCreateRequest> requests) {
        for (NotificationCreateRequest request : requests) {
            create(request);
        }
    }

    @Transactional
    public NotificationResponse markRead(Long notificationId, Long userId) {
        Notification notification = requireOwnedNotification(notificationId, userId);
        if (notification.getReadStatus() == 0) {
            notification.setReadStatus(1);
            notification.setReadAt(LocalDateTime.now());
            notificationMapper.updateById(notification);
        }
        return toResponse(notification);
    }

    @Transactional
    public long markAllRead(Long userId) {
        List<Notification> notifications = notificationMapper.selectList(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getReadStatus, 0));
        LocalDateTime now = LocalDateTime.now();
        notifications.forEach(notification -> {
            notification.setReadStatus(1);
            notification.setReadAt(now);
            notificationMapper.updateById(notification);
        });
        return notifications.size();
    }

    private Notification requireOwnedNotification(Long notificationId, Long userId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "通知不存在");
        }
        if (!notification.getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "无权操作该通知");
        }
        return notification;
    }

    private PageResponse<NotificationResponse> toPageResponse(Page<Notification> page) {
        PageResponse<NotificationResponse> response = new PageResponse<>();
        response.setPage(page.getCurrent());
        response.setSize(page.getSize());
        response.setTotal(page.getTotal());
        response.setTotalPages(page.getPages());
        response.setRecords(page.getRecords().stream().map(this::toResponse).toList());
        return response;
    }

    private NotificationResponse toResponse(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setUserId(notification.getUserId());
        response.setType(notification.getType());
        response.setTitle(notification.getTitle());
        response.setContent(notification.getContent());
        response.setRelatedClueId(notification.getRelatedClueId());
        response.setRead(notification.getReadStatus() != null && notification.getReadStatus() == 1);
        response.setCreatedAt(notification.getCreatedAt());
        response.setReadAt(notification.getReadAt());
        return response;
    }

    private long normalizePageSize(long size) {
        return Math.min(Math.max(size, 1), 50);
    }

    private String normalizeRequired(String value, String message) {
        String normalized = value == null ? null : value.trim();
        if (!StringUtils.hasText(normalized)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, message);
        }
        return normalized;
    }
}
