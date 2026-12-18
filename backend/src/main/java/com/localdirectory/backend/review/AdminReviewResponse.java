package com.localdirectory.backend.review;

import java.time.Instant;

public record AdminReviewResponse(
        String id,
        String businessId,
        String userId,
        String userName,
        int rating,
        String comment,
        boolean hidden,
        OwnerReply ownerReply,
        Instant createdAt) {

    public static AdminReviewResponse from(Review review) {
        return new AdminReviewResponse(review.getId(), review.getBusinessId(), review.getUserId(),
                review.getUserName(), review.getRating(), review.getComment(), review.isHidden(),
                review.getOwnerReply(), review.getCreatedAt());
    }
}
