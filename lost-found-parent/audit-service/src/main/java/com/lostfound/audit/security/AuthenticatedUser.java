package com.lostfound.audit.security;

import java.util.List;

public record AuthenticatedUser(Long userId, String username, String nickname, List<String> roles) {

    public boolean isAdmin() {
        return roles != null && roles.contains("ADMIN");
    }
}
