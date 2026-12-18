package com.localdirectory.backend.category;

import jakarta.validation.constraints.NotNull;

public record CategoryActiveRequest(@NotNull Boolean active) {
}
