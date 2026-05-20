package com.lostfound.audit.controller;

import com.lostfound.audit.dto.AuditActionRequest;
import com.lostfound.audit.dto.AuditRecordResponse;
import com.lostfound.audit.dto.PageResponse;
import com.lostfound.audit.security.AuthenticatedUser;
import com.lostfound.audit.security.RequestUserResolver;
import com.lostfound.audit.service.AuditService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/audits")
public class AuditController {

    private final AuditService auditService;
    private final RequestUserResolver requestUserResolver;

    public AuditController(AuditService auditService, RequestUserResolver requestUserResolver) {
        this.auditService = auditService;
        this.requestUserResolver = requestUserResolver;
    }

    @GetMapping("/pending")
    public PageResponse<AuditRecordResponse> pending(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return auditService.pagePending(page, size);
    }

    @PostMapping("/{clueId}/approve")
    public AuditRecordResponse approve(
            @PathVariable Long clueId,
            @Valid @RequestBody(required = false) AuditActionRequest request,
            HttpServletRequest httpServletRequest
    ) {
        AuthenticatedUser user = requireAdmin(httpServletRequest);
        return auditService.approve(clueId, request, user);
    }

    @PostMapping("/{clueId}/reject")
    public AuditRecordResponse reject(
            @PathVariable Long clueId,
            @Valid @RequestBody AuditActionRequest request,
            HttpServletRequest httpServletRequest
    ) {
        AuthenticatedUser user = requireAdmin(httpServletRequest);
        return auditService.reject(clueId, request, user);
    }

    @GetMapping("/records")
    public PageResponse<AuditRecordResponse> records(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String status,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return auditService.pageRecords(page, size, status);
    }

    private AuthenticatedUser requireAdmin(HttpServletRequest request) {
        AuthenticatedUser user = requestUserResolver.resolve(request);
        return requestUserResolver.requireAdmin(user);
    }
}
