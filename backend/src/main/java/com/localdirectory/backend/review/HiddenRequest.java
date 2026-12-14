package com.localdirectory.backend.review;

import jakarta.validation.constraints.NotNull;

public record HiddenRequest(
        @NotNull(message = "hidden is required")
        Boolean hidden) {
}
