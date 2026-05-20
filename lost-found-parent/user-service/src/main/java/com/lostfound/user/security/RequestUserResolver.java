package com.lostfound.user.security;

import com.lostfound.user.exception.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;

@Component
public class RequestUserResolver {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenProvider jwtTokenProvider;

    public RequestUserResolver(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public AuthenticatedUser resolve(HttpServletRequest request) {
        String forwardedUserId = request.getHeader("X-User-Id");
        if (StringUtils.hasText(forwardedUserId)) {
            return new AuthenticatedUser(
                    Long.valueOf(forwardedUserId),
                    request.getHeader("X-Username"),
                    request.getHeader("X-User-Nickname"),
                    splitRoles(request.getHeader("X-User-Roles"))
            );
        }

        String authorization = request.getHeader("Authorization");
        if (!StringUtils.hasText(authorization) || !authorization.startsWith(BEARER_PREFIX)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "缺少登录凭证");
        }
        return jwtTokenProvider.parse(authorization.substring(BEARER_PREFIX.length()));
    }

    private List<String> splitRoles(String rolesHeader) {
        if (!StringUtils.hasText(rolesHeader)) {
            return List.of();
        }
        return Arrays.stream(rolesHeader.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toList();
    }
}
