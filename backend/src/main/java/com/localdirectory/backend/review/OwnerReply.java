package com.localdirectory.backend.review;

import java.time.Instant;

public record OwnerReply(String text, Instant repliedAt) {
}