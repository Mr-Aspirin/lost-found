package com.lostfound.subscription.security;

import java.util.List;

public record AuthenticatedUser(
        Long userId,
        String username,
        String nickname,
        List<String> roles
) {
}
