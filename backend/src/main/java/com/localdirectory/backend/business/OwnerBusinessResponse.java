package com.localdirectory.backend.business;

import java.time.Instant;
import java.util.List;

public record OwnerBusinessResponse(
        String id,
        String name,
        String description,
        String categorySlug,
        List<String> tags,
        Address address,
        double latitude,
        double longitude,
        String phone,
        String email,
        String website,
        int priceRange,
        List<DayHours> hours,
        List<BusinessImage> images,
        BusinessStatus status,
        String rejectionReason,
        boolean active,
        double averageRating,
        int reviewCount,
        Instant createdAt,
        Instant updatedAt) {

    public static OwnerBusinessResponse from(Business b) {
        // GeoJsonPoint stores x = longitude and y = latitude
        return new OwnerBusinessResponse(
                b.getId(), b.getName(), b.getDescription(), b.getCategorySlug(), b.getTags(),
                b.getAddress(), b.getLocation().getY(), b.getLocation().getX(),
                b.getPhone(), b.getEmail(), b.getWebsite(), b.getPriceRange(),
                b.getHours(), b.getImages() == null ? List.of() : b.getImages(),
                b.getStatus(), b.getRejectionReason(),
                b.isActive(), b.getAverageRating(), b.getReviewCount(),
                b.getCreatedAt(), b.getUpdatedAt());
    }
}