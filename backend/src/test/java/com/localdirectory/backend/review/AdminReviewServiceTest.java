package com.localdirectory.backend.review;

import com.localdirectory.backend.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminReviewServiceTest {

    @Mock private ReviewRepository reviewRepository;
    @Mock private RatingService ratingService;

    @Test
    void setHidden_savesAndRecalculates() {
        AdminReviewService service = new AdminReviewService(reviewRepository, ratingService);
        Review r = new Review();
        r.setId("r1");
        r.setBusinessId("b1");
        when(reviewRepository.findById("r1")).thenReturn(Optional.of(r));
        when(reviewRepository.save(any(Review.class))).thenAnswer(inv -> inv.getArgument(0));

        service.setHidden("r1", true);

        assertThat(r.isHidden()).isTrue();
        verify(ratingService).recalculate("b1");
    }

    @Test
    void setHidden_unknownReview_returns404() {
        AdminReviewService service = new AdminReviewService(reviewRepository, ratingService);
        when(reviewRepository.findById("nope")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.setHidden("nope", true))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(ratingService, never()).recalculate(any());
    }
}
