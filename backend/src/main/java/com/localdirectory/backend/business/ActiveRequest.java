package com.localdirectory.backend.business;

import jakarta.validation.constraints.NotNull;

public record ActiveRequest(

        @NotNull(message = "Active flag is required")
        Boolean active) {
}