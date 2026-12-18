package com.localdirectory.backend.user;

import java.time.Instant;

public record AdminUserResponse(String id, String name, String email, Role role, boolean enabled, Instant createdAt) {

    public static AdminUserResponse from(User user) {
        return new AdminUserResponse(user.getId(), user.getName(), user.getEmail(),
                user.getRole(), user.isEnabled(), user.getCreatedAt());
    }
}
