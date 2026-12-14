package com.localdirectory.backend.review;

import java.time.Instant;

public record ReviewResponse(
        String id,
        String userName,
        int rating,
        String comment,
        OwnerReply ownerReply,
        Instant createdAt,
        Instant updatedAt) {

    public static ReviewResponse from(Review r) {
        return new ReviewResponse(r.getId(), r.getUserName(), r.getRating(), r.getComment(),
                r.getOwnerReply(), r.getCreatedAt(), r.getUpdatedAt());
    }
}
