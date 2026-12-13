package com.localdirectory.backend.business;

import java.time.Instant;

public record AdminBusinessResponse(
        String id,
        String ownerId,
        String name,
        String description,
        String categorySlug,
        Address address,
        double latitude,
        double longitude,
        String phone,
        String email,
        String website,
        BusinessStatus status,
        String rejectionReason,
        boolean active,
        Instant createdAt,
        Instant updatedAt) {

    public static AdminBusinessResponse from(Business b) {
        return new AdminBusinessResponse(
                b.getId(), b.getOwnerId(), b.getName(), b.getDescription(), b.getCategorySlug(),
                b.getAddress(), b.getLocation().getY(), b.getLocation().getX(),
                b.getPhone(), b.getEmail(), b.getWebsite(),
                b.getStatus(), b.getRejectionReason(), b.isActive(),
                b.getCreatedAt(), b.getUpdatedAt());
    }
}