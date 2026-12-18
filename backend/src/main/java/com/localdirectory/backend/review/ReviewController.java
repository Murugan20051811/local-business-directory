package com.localdirectory.backend.review;

import com.localdirectory.backend.common.PageResponse;
import com.localdirectory.backend.user.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/businesses/{businessId}/reviews")
    public PageResponse<ReviewResponse> list(@PathVariable String businessId,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "20") int size) {
        return reviewService.listForBusiness(businessId, page, size);
    }

    @GetMapping("/owner/businesses/{businessId}/reviews")
    public PageResponse<ReviewResponse> listForOwner(@AuthenticationPrincipal User owner,
                                                     @PathVariable String businessId,
                                                     @RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "20") int size) {
        return reviewService.listForOwner(owner, businessId, page, size);
    }

    @GetMapping("/businesses/{businessId}/reviews/mine")
    public ReviewResponse mine(@AuthenticationPrincipal User user, @PathVariable String businessId) {
        return reviewService.getMine(user, businessId);
    }

    @PostMapping("/businesses/{businessId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(@AuthenticationPrincipal User user,
                                 @PathVariable String businessId,
                                 @Valid @RequestBody ReviewRequest request) {
        return reviewService.create(user, businessId, request);
    }

    @PutMapping("/reviews/{reviewId}")
    public ReviewResponse update(@AuthenticationPrincipal User user,
                                 @PathVariable String reviewId,
                                 @Valid @RequestBody ReviewRequest request) {
        return reviewService.update(user, reviewId, request);
    }

    @DeleteMapping("/reviews/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal User user, @PathVariable String reviewId) {
        reviewService.delete(user, reviewId);
    }

    @PutMapping("/reviews/{reviewId}/reply")
    public ReviewResponse reply(@AuthenticationPrincipal User owner,
                                @PathVariable String reviewId,
                                @Valid @RequestBody ReplyRequest request) {
        return reviewService.reply(owner, reviewId, request);
    }
}
