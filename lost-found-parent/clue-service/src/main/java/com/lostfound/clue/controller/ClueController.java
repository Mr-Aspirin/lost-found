package com.lostfound.clue.controller;

import com.lostfound.clue.dto.ClueCreateRequest;
import com.lostfound.clue.dto.ClueQueryRequest;
import com.lostfound.clue.dto.ClueResponse;
import com.lostfound.clue.dto.ClueStatusUpdateRequest;
import com.lostfound.clue.dto.PageResponse;
import com.lostfound.clue.security.AuthenticatedUser;
import com.lostfound.clue.security.RequestUserResolver;
import com.lostfound.clue.service.ClueService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/clues")
public class ClueController {

    private final ClueService clueService;
    private final RequestUserResolver requestUserResolver;

    public ClueController(ClueService clueService, RequestUserResolver requestUserResolver) {
        this.clueService = clueService;
        this.requestUserResolver = requestUserResolver;
    }

    @PostMapping
    public ClueResponse create(@Valid @RequestBody ClueCreateRequest request, HttpServletRequest httpServletRequest) {
        AuthenticatedUser user = requestUserResolver.resolve(httpServletRequest);
        return clueService.create(user, request);
    }

    @GetMapping
    public PageResponse<ClueResponse> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String clueType,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location
    ) {
        ClueQueryRequest query = new ClueQueryRequest(page, size, null, location, clueType, category, status, false);
        return clueService.page(query);
    }

    @GetMapping("/{id}")
    public ClueResponse detail(@PathVariable Long id) {
        return clueService.getById(id);
    }

    @GetMapping("/search")
    public PageResponse<ClueResponse> search(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String clueType,
            @RequestParam(required = false) String status
    ) {
        ClueQueryRequest query = new ClueQueryRequest(page, size, keyword, location, clueType, category, status, false);
        return clueService.page(query);
    }

    @GetMapping("/mine")
    public PageResponse<ClueResponse> mine(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest httpServletRequest
    ) {
        AuthenticatedUser user = requestUserResolver.resolve(httpServletRequest);
        return clueService.pageMine(user.userId(), page, size);
    }

    @PostMapping("/{id}/like")
    public ClueResponse like(@PathVariable Long id, HttpServletRequest httpServletRequest) {
        AuthenticatedUser user = requestUserResolver.resolve(httpServletRequest);
        return clueService.like(id, user.userId());
    }

    @PutMapping("/{id}/status")
    public ClueResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ClueStatusUpdateRequest request,
            HttpServletRequest httpServletRequest
    ) {
        AuthenticatedUser user = requestUserResolver.resolve(httpServletRequest);
        return clueService.updateStatus(id, request, user);
    }

    @GetMapping("/{id}/raw")
    public ClueResponse raw(@PathVariable Long id, HttpServletRequest httpServletRequest) {
        requestUserResolver.resolve(httpServletRequest);
        return clueService.getRawById(id);
    }
}
