package com.localdirectory.backend.business;

import java.time.Instant;

public record BusinessSummary(
        String id,
        String name,
        String categorySlug,
        String city,
        int priceRange,
        double averageRating,
        int reviewCount,
        String imageUrl,
        boolean studentDiscount,
        double latitude,
        double longitude) {

    public static BusinessSummary from(Business b, Instant now) {
        String image = b.getImages() == null || b.getImages().isEmpty()
                ? null : b.getImages().get(0).url();
        boolean discount = b.getStudentDiscountValidUntil() != null
                && b.getStudentDiscountValidUntil().isAfter(now);
        String city = b.getAddress() == null ? null : b.getAddress().city();
        // GeoJsonPoint: x = longitude, y = latitude
        return new BusinessSummary(
                b.getId(), b.getName(), b.getCategorySlug(), city, b.getPriceRange(),
                b.getAverageRating(), b.getReviewCount(), image, discount,
                b.getLocation().getY(), b.getLocation().getX());
    }
}