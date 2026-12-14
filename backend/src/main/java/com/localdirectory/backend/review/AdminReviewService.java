package com.localdirectory.backend.review;

import com.localdirectory.backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AdminReviewService {

    private final ReviewRepository reviewRepository;
    private final RatingService ratingService;

    public AdminReviewService(ReviewRepository reviewRepository, RatingService ratingService) {
        this.reviewRepository = reviewRepository;
        this.ratingService = ratingService;
    }

    public ReviewResponse setHidden(String reviewId, boolean hidden) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        review.setHidden(hidden);
        Review saved = reviewRepository.save(review);
        ratingService.recalculate(saved.getBusinessId());
        return ReviewResponse.from(saved);
    }
}
