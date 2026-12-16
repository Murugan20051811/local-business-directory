package com.localdirectory.backend.review;

import com.localdirectory.backend.business.Business;
import com.localdirectory.backend.business.BusinessRepository;
import com.localdirectory.backend.business.BusinessStatus;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import com.localdirectory.backend.user.User;
import org.junit.jupiter.api.BeforeEach;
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
class ReviewServiceMineTest {

    @Mock private ReviewRepository reviewRepository;
    @Mock private BusinessRepository businessRepository;
    @Mock private RatingService ratingService;

    private ReviewService service;
    private User asha;

    @BeforeEach
    void setUp() {
        service = new ReviewService(reviewRepository, businessRepository, ratingService);
        asha = new User();
        asha.setId("asha");
        asha.setName("Asha");
    }

    private Business business(BusinessStatus status) {
        Business b = new Business();
        b.setId("b1");
        b.setOwnerId("ravi");
        b.setStatus(status);
        b.setActive(true);
        return b;
    }

    private Review review(String userId) {
        Review r = new Review();
        r.setId("r1");
        r.setBusinessId("b1");
        r.setUserId(userId);
        return r;
    }

    @Test
    void getMine_returnsTheUsersOwnReview() {
        when(businessRepository.findById("b1")).thenReturn(Optional.of(business(BusinessStatus.APPROVED)));
        when(reviewRepository.findByBusinessIdAndUserId("b1", "asha")).thenReturn(Optional.of(review("asha")));

        ReviewResponse response = service.getMine(asha, "b1");

        assertThat(response.id()).isEqualTo("r1");
    }

    @Test
    void getMine_returns404WhenTheUserHasNotReviewed() {
        when(businessRepository.findById("b1")).thenReturn(Optional.of(business(BusinessStatus.APPROVED)));
        when(reviewRepository.findByBusinessIdAndUserId("b1", "asha")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getMine(asha, "b1")).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getMine_returns404ForNonPublicBusiness() {
        when(businessRepository.findById("b1")).thenReturn(Optional.of(business(BusinessStatus.PENDING)));

        assertThatThrownBy(() -> service.getMine(asha, "b1")).isInstanceOf(ResourceNotFoundException.class);
        verify(reviewRepository, never()).findByBusinessIdAndUserId(any(), any());
    }
}