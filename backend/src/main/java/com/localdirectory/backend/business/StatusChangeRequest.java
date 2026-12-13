package com.localdirectory.backend.business;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StatusChangeRequest(

        @NotNull(message = "Status is required")
        BusinessStatus status,

        @Size(max = 300, message = "Reason must be at most 300 characters")
        String reason) {
}