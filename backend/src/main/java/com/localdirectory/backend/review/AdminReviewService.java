package com.localdirectory.backend.review;

import com.localdirectory.backend.exception.ResourceNotFoundException;
import com.localdirectory.backend.common.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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

    public PageResponse<AdminReviewResponse> list(boolean hidden, int page, int size) {
        var pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.of(reviewRepository.findByHidden(hidden, pageable).map(AdminReviewResponse::from));
    }
}
