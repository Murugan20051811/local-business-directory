package com.localdirectory.backend.business;

public record BusinessFilter(
        String q,
        String category,
        Integer minPrice,
        Integer maxPrice,
        Double minRating,
        boolean studentDiscount,
        String sort) {
}