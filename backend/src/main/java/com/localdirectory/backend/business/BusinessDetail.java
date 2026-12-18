package com.localdirectory.backend.business;

import java.time.Instant;
import java.util.List;

public record BusinessDetail(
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
        List<String> imageUrls,
        double averageRating,
        int reviewCount,
        boolean studentDiscount) {

    public static BusinessDetail from(Business b, Instant now) {
        boolean discount = b.getStudentDiscountValidUntil() != null
                && b.getStudentDiscountValidUntil().isAfter(now);
        // GeoJsonPoint: x = longitude, y = latitude
        return new BusinessDetail(
                b.getId(), b.getName(), b.getDescription(), b.getCategorySlug(), b.getTags(),
                b.getAddress(), b.getLocation().getY(), b.getLocation().getX(),
                b.getPhone(), b.getEmail(), b.getWebsite(), b.getPriceRange(), b.getHours(),
                b.getImages() == null ? List.of() : b.getImages().stream().map(BusinessImage::url).toList(),
                b.getAverageRating(), b.getReviewCount(), discount);
    }
}