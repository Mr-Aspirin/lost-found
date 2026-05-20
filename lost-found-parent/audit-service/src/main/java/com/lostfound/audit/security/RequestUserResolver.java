package com.lostfound.audit.security;

import com.lostfound.audit.exception.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;

@Component
public class RequestUserResolver {

    public AuthenticatedUser resolve(HttpServletRequest request) {
        String userId = request.getHeader("X-User-Id");
        if (!StringUtils.hasText(userId)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "缺少登录用户信息");
        }
        return new AuthenticatedUser(
                Long.valueOf(userId),
                request.getHeader("X-Username"),
                request.getHeader("X-User-Nickname"),
                splitRoles(request.getHeader("X-User-Roles"))
        );
    }

    public AuthenticatedUser requireAdmin(AuthenticatedUser user) {
        if (!user.isAdmin()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "需要管理员权限");
        }
        return user;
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
