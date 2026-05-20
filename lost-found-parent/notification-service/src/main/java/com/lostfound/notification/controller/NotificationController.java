package com.lostfound.notification.controller;

import com.lostfound.notification.dto.NotificationCreateRequest;
import com.lostfound.notification.dto.NotificationResponse;
import com.lostfound.notification.dto.PageResponse;
import com.lostfound.notification.dto.UnreadCountResponse;
import com.lostfound.notification.exception.ApiException;
import com.lostfound.notification.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.util.StringUtils;

import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public PageResponse<NotificationResponse> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest request
    ) {
        return notificationService.pageUserNotifications(requireUserId(request), page, size);
    }

    @GetMapping("/unread-count")
    public UnreadCountResponse unreadCount(HttpServletRequest request) {
        return new UnreadCountResponse(notificationService.countUnread(requireUserId(request)));
    }

    @PutMapping("/{id}/read")
    public NotificationResponse markRead(@PathVariable Long id, HttpServletRequest request) {
        return notificationService.markRead(id, requireUserId(request));
    }

    @PutMapping("/read-all")
    public UnreadCountResponse markAllRead(HttpServletRequest request) {
        long affected = notificationService.markAllRead(requireUserId(request));
        return new UnreadCountResponse(affected);
    }

    @PostMapping("/internal")
    public NotificationResponse createInternal(
            @Valid @RequestBody NotificationCreateRequest request,
            @RequestHeader(value = "X-Internal-Token", required = false) String internalToken
    ) {
        requireInternalToken(internalToken);
        return notificationService.create(request);
    }

    @PostMapping("/internal/batch")
    public UnreadCountResponse createBatchInternal(
            @Valid @RequestBody List<NotificationCreateRequest> requests,
            @RequestHeader(value = "X-Internal-Token", required = false) String internalToken
    ) {
        requireInternalToken(internalToken);
        notificationService.createBatch(requests);
        return new UnreadCountResponse(requests.size());
    }

    private Long requireUserId(HttpServletRequest request) {
        String userId = request.getHeader("X-User-Id");
        if (!StringUtils.hasText(userId)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "缺少登录用户信息");
        }
        return Long.valueOf(userId);
    }

    private void requireInternalToken(String internalToken) {
        if (!StringUtils.hasText(internalToken) || !"lost-found-internal".equals(internalToken)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "缺少内部调用凭证");
        }
    }
}
