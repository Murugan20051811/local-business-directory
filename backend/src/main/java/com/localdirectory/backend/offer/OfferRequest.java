package com.localdirectory.backend.offer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record OfferRequest(

        @NotBlank(message = "Title is required")
        @Size(min = 3, max = 100, message = "Title must be 3 to 100 characters")
        String title,

        @Size(max = 500, message = "Description must be at most 500 characters")
        String description,

        @NotNull(message = "studentOnly is required")
        Boolean studentOnly,

        @NotNull(message = "startDate is required")
        Instant startDate,

        @NotNull(message = "endDate is required")
        Instant endDate) {
}
