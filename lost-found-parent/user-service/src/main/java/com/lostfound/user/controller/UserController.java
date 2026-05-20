package com.lostfound.user.controller;

import com.lostfound.user.dto.AuthTokenResponse;
import com.lostfound.user.dto.LoginRequest;
import com.lostfound.user.dto.RegisterRequest;
import com.lostfound.user.dto.UpdateNicknameRequest;
import com.lostfound.user.dto.UpdatePasswordRequest;
import com.lostfound.user.dto.UserProfileResponse;
import com.lostfound.user.security.AuthenticatedUser;
import com.lostfound.user.security.RequestUserResolver;
import com.lostfound.user.service.UserAccountService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserAccountService userAccountService;
    private final RequestUserResolver requestUserResolver;

    public UserController(UserAccountService userAccountService, RequestUserResolver requestUserResolver) {
        this.userAccountService = userAccountService;
        this.requestUserResolver = requestUserResolver;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserProfileResponse register(@Valid @RequestBody RegisterRequest request) {
        return userAccountService.register(request);
    }

    @PostMapping("/login")
    public AuthTokenResponse login(@Valid @RequestBody LoginRequest request) {
        return userAccountService.login(request);
    }

    @GetMapping("/me")
    public UserProfileResponse me(HttpServletRequest request) {
        AuthenticatedUser user = requestUserResolver.resolve(request);
        return userAccountService.getById(user.userId());
    }

    @PatchMapping("/me/nickname")
    public AuthTokenResponse updateNickname(@Valid @RequestBody UpdateNicknameRequest request, HttpServletRequest httpRequest) {
        AuthenticatedUser user = requestUserResolver.resolve(httpRequest);
        return userAccountService.updateNickname(user.userId(), request);
    }

    @PatchMapping("/me/password")
    public AuthTokenResponse updatePassword(@Valid @RequestBody UpdatePasswordRequest request, HttpServletRequest httpRequest) {
        AuthenticatedUser user = requestUserResolver.resolve(httpRequest);
        return userAccountService.updatePassword(user.userId(), request);
    }

    @GetMapping("/{id}")
    public UserProfileResponse getById(@PathVariable Long id) {
        return userAccountService.getById(id);
    }
}
