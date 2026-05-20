package com.lostfound.subscription.controller;

import com.lostfound.subscription.dto.PageResponse;
import com.lostfound.subscription.dto.SubscriptionCreateRequest;
import com.lostfound.subscription.dto.SubscriptionMatchResponse;
import com.lostfound.subscription.dto.SubscriptionResponse;
import com.lostfound.subscription.security.AuthenticatedUser;
import com.lostfound.subscription.security.RequestUserResolver;
import com.lostfound.subscription.service.SubscriptionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final RequestUserResolver requestUserResolver;

    public SubscriptionController(SubscriptionService subscriptionService, RequestUserResolver requestUserResolver) {
        this.subscriptionService = subscriptionService;
        this.requestUserResolver = requestUserResolver;
    }

    @PostMapping
    public SubscriptionResponse create(@Valid @RequestBody SubscriptionCreateRequest request, HttpServletRequest httpServletRequest) {
        AuthenticatedUser user = requestUserResolver.resolve(httpServletRequest);
        return subscriptionService.create(user.userId(), request);
    }

    @GetMapping("/mine")
    public PageResponse<SubscriptionResponse> mine(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest httpServletRequest
    ) {
        AuthenticatedUser user = requestUserResolver.resolve(httpServletRequest);
        return subscriptionService.pageMine(user.userId(), page, size);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, HttpServletRequest httpServletRequest) {
        AuthenticatedUser user = requestUserResolver.resolve(httpServletRequest);
        subscriptionService.delete(user.userId(), id);
    }

    @GetMapping("/matches")
    public PageResponse<SubscriptionMatchResponse> matches(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest httpServletRequest
    ) {
        AuthenticatedUser user = requestUserResolver.resolve(httpServletRequest);
        return subscriptionService.pageMatches(user.userId(), page, size);
    }
}
