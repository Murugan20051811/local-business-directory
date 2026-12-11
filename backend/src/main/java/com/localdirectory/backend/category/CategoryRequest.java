package com.localdirectory.backend.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoryRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 60, message = "Name must be at most 60 characters")
        String name,

        @NotBlank(message = "Slug is required")
        @Size(max = 60, message = "Slug must be at most 60 characters")
        @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$",
                message = "Slug must be lowercase letters, digits and single hyphens")
        String slug,

        @Size(max = 200, message = "Description must be at most 200 characters")
        String description) {
}