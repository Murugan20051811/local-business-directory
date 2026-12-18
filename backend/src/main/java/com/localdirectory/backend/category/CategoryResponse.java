package com.localdirectory.backend.category;

public record CategoryResponse(String id, String name, String slug, String description, boolean active) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.isActive());
    }
}