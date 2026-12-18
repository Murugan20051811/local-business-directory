package com.localdirectory.backend.review;

import com.localdirectory.backend.business.Business;
import com.localdirectory.backend.business.BusinessRepository;
import com.localdirectory.backend.business.BusinessStatus;
import com.localdirectory.backend.common.PageResponse;
import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import com.localdirectory.backend.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class ReviewService {

    private static final int MAX_PAGE_SIZE = 50;

    private final ReviewRepository reviewRepository;
    private final BusinessRepository businessRepository;
    private final RatingService ratingService;

    public ReviewService(ReviewRepository reviewRepository, BusinessRepository businessRepository,
                         RatingService ratingService) {
        this.reviewRepository = reviewRepository;
        this.businessRepository = businessRepository;
        this.ratingService = ratingService;
    }

    public ReviewResponse getMine(User user, String businessId) {
        findPublicBusiness(businessId);
        return reviewRepository.findByBusinessIdAndUserId(businessId, user.getId())
                .map(ReviewResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("You have not reviewed this business"));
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

        Review saved = reviewRepository.save(review);
        ratingService.recalculate(businessId);
        return ReviewResponse.from(saved);
    }

    public PageResponse<ReviewResponse> listForBusiness(String businessId, int page, int size) {
        findPublicBusiness(businessId);

        return listVisibleReviews(businessId, page, size);
    }

    public PageResponse<ReviewResponse> listForOwner(User owner, String businessId, int page, int size) {
        businessRepository.findById(businessId)
                .filter(business -> owner.getId().equals(business.getOwnerId()))
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
        return listVisibleReviews(businessId, page, size);
    }

    private PageResponse<ReviewResponse> listVisibleReviews(String businessId, int page, int size) {
        Pageable pageable = PageRequest.of(
                Math.max(0, page),
                Math.min(Math.max(1, size), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")));

        Page<ReviewResponse> result = reviewRepository
                .findByBusinessIdAndHiddenFalse(businessId, pageable)
                .map(ReviewResponse::from);
        return PageResponse.of(result);
    }

    public ReviewResponse update(User user, String reviewId, ReviewRequest request) {
        Review review = findMine(user, reviewId);
        review.setRating(request.rating());
        review.setComment(cleanComment(request.comment()));
        Review saved = reviewRepository.save(review);
        ratingService.recalculate(saved.getBusinessId());
        return ReviewResponse.from(saved);
    }

    public void delete(User user, String reviewId) {
        Review review = findMine(user, reviewId);
        reviewRepository.delete(review);
        ratingService.recalculate(review.getBusinessId());
    }

    public ReviewResponse reply(User owner, String reviewId, ReplyRequest request) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        boolean ownsBusiness = businessRepository.findById(review.getBusinessId())
                .map(b -> owner.getId().equals(b.getOwnerId()))
                .orElse(false);
        if (!ownsBusiness) {
            throw new ResourceNotFoundException("Review not found");
        }

        review.setOwnerReply(new OwnerReply(request.text().trim(), Instant.now()));
        return ReviewResponse.from(reviewRepository.save(review));
    }

    /** Someone else's review looks like it does not exist. */
    Review findMine(User user, String reviewId) {
        return reviewRepository.findById(reviewId)
                .filter(r -> r.getUserId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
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
