package com.localdirectory.backend.auth;

public record AuthResponse(String token, String tokenType, long expiresInSeconds, UserResponse user) {
}