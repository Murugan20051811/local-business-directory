package com.localdirectory.backend.review;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReplyRequest(
        @NotBlank(message = "Reply text is required")
        @Size(max = 1000, message = "Reply must be at most 1000 characters")
        String text) {
}
