package com.localdirectory.backend.review;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/reviews")
public class AdminReviewController {

    private final AdminReviewService adminReviewService;

    public AdminReviewController(AdminReviewService adminReviewService) {
        this.adminReviewService = adminReviewService;
    }

    @PatchMapping("/{reviewId}/hidden")
    public ReviewResponse setHidden(@PathVariable String reviewId,
                                    @Valid @RequestBody HiddenRequest request) {
        return adminReviewService.setHidden(reviewId, request.hidden());
    }
}
