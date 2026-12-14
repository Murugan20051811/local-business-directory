package com.localdirectory.backend.review;

import com.localdirectory.backend.business.Business;
import com.localdirectory.backend.business.BusinessRepository;
import com.localdirectory.backend.business.BusinessStatus;
import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import com.localdirectory.backend.user.User;
import org.springframework.stereotype.Service;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BusinessRepository businessRepository;

    public ReviewService(ReviewRepository reviewRepository, BusinessRepository businessRepository) {
        this.reviewRepository = reviewRepository;
        this.businessRepository = businessRepository;
    }

    public ReviewResponse create(User user, String businessId, ReviewRequest request) {
        Business business = findPublicBusiness(businessId);

        if (user.getId().equals(business.getOwnerId())) {
            throw new ConflictException("You cannot review your own business");
        }
        if (reviewRepository.existsByBusinessIdAndUserId(businessId, user.getId())) {
            throw new ConflictException("You have already reviewed this business");
        }

        Review review = new Review();
        review.setBusinessId(businessId);
        review.setUserId(user.getId());
        review.setUserName(user.getName());
        review.setRating(request.rating());
        review.setComment(cleanComment(request.comment()));

        return ReviewResponse.from(reviewRepository.save(review));
    }

    /** A business that is not public looks like it does not exist. */
    Business findPublicBusiness(String businessId) {
        return businessRepository.findById(businessId)
                .filter(b -> b.getStatus() == BusinessStatus.APPROVED && b.isActive())
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
    }

    static String cleanComment(String comment) {
        if (comment == null) {
            return null;
        }
        String trimmed = comment.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
