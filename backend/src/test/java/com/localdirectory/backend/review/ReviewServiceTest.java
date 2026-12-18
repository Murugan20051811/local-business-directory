package com.localdirectory.backend.review;

import com.localdirectory.backend.business.Business;
import com.localdirectory.backend.business.BusinessRepository;
import com.localdirectory.backend.business.BusinessStatus;
import com.localdirectory.backend.common.PageResponse;
import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import com.localdirectory.backend.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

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
        lenient().when(reviewRepository.save(any(Review.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private Business business(BusinessStatus status, boolean active) {
        Business b = new Business();
        b.setId("b1");
        b.setOwnerId("ravi");
        b.setStatus(status);
        b.setActive(active);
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
    void create_savesWithUserFromTokenAndRecalculates() {
        when(businessRepository.findById("b1")).thenReturn(Optional.of(business(BusinessStatus.APPROVED, true)));
        when(reviewRepository.existsByBusinessIdAndUserId("b1", "asha")).thenReturn(false);

        ReviewResponse response = service.create(asha, "b1", new ReviewRequest(5, "  Great  "));

        assertThat(response.userName()).isEqualTo("Asha");
        assertThat(response.comment()).isEqualTo("Great");
        verify(ratingService).recalculate("b1");
    }

    @Test
    void create_refusesDuplicate() {
        when(businessRepository.findById("b1")).thenReturn(Optional.of(business(BusinessStatus.APPROVED, true)));
        when(reviewRepository.existsByBusinessIdAndUserId("b1", "asha")).thenReturn(true);

        assertThatThrownBy(() -> service.create(asha, "b1", new ReviewRequest(5, null)))
                .isInstanceOf(ConflictException.class);
        verify(reviewRepository, never()).save(any());
        verify(ratingService, never()).recalculate(any());
    }

    @Test
    void create_refusesOwnerReviewingOwnBusiness() {
        when(businessRepository.findById("b1")).thenReturn(Optional.of(business(BusinessStatus.APPROVED, true)));
        User ravi = new User();
        ravi.setId("ravi");

        assertThatThrownBy(() -> service.create(ravi, "b1", new ReviewRequest(5, null)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void create_returns404ForNonPublicBusiness() {
        when(businessRepository.findById("b1")).thenReturn(Optional.of(business(BusinessStatus.PENDING, true)));

        assertThatThrownBy(() -> service.create(asha, "b1", new ReviewRequest(5, null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void listForOwner_returnsReviewsForOwnBusiness() {
        User ravi = new User();
        ravi.setId("ravi");
        when(businessRepository.findById("b1")).thenReturn(Optional.of(business(BusinessStatus.PENDING, true)));
        when(reviewRepository.findByBusinessIdAndHiddenFalse(eq("b1"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(review("meena"))));

        PageResponse<ReviewResponse> response = service.listForOwner(ravi, "b1", 0, 20);

        assertThat(response.totalElements()).isEqualTo(1);
        assertThat(response.content()).hasSize(1);
    }

    @Test
    void listForOwner_returns404ForAnotherOwnersBusiness() {
        when(businessRepository.findById("b1"))
                .thenReturn(Optional.of(business(BusinessStatus.APPROVED, true)));

        assertThatThrownBy(() -> service.listForOwner(asha, "b1", 0, 20))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(reviewRepository, never()).findByBusinessIdAndHiddenFalse(any(), any(Pageable.class));
    }

    @Test
    void update_changesOnlyRatingAndComment_andRecalculates() {
        Review r = review("asha");
        r.setHidden(true);
        when(reviewRepository.findById("r1")).thenReturn(Optional.of(r));

        ReviewResponse response = service.update(asha, "r1", new ReviewRequest(3, " ok "));

        assertThat(response.rating()).isEqualTo(3);
        assertThat(response.comment()).isEqualTo("ok");
        assertThat(r.isHidden()).isTrue();
        verify(ratingService).recalculate("b1");
    }

    @Test
    void update_returns404ForSomeoneElsesReview() {
        when(reviewRepository.findById("r1")).thenReturn(Optional.of(review("meena")));

        assertThatThrownBy(() -> service.update(asha, "r1", new ReviewRequest(3, null)))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void delete_removesOwnReviewAndRecalculates() {
        Review r = review("asha");
        when(reviewRepository.findById("r1")).thenReturn(Optional.of(r));

        service.delete(asha, "r1");

        verify(reviewRepository).delete(r);
        verify(ratingService).recalculate("b1");
    }

    @Test
    void delete_returns404ForSomeoneElsesReview() {
        when(reviewRepository.findById("r1")).thenReturn(Optional.of(review("meena")));

        assertThatThrownBy(() -> service.delete(asha, "r1"))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(reviewRepository, never()).delete(any(Review.class));
        verify(ratingService, never()).recalculate(any());
    }

    @Test
    void reply_worksForTheBusinessOwner_andTrimsText() {
        Review r = review("asha");
        when(reviewRepository.findById("r1")).thenReturn(Optional.of(r));
        when(businessRepository.findById("b1")).thenReturn(Optional.of(business(BusinessStatus.APPROVED, true)));
        User ravi = new User();
        ravi.setId("ravi");

        ReviewResponse response = service.reply(ravi, "r1", new ReplyRequest("  Thanks  "));

        assertThat(response.ownerReply().text()).isEqualTo("Thanks");
    }

    @Test
    void reply_returns404ForAnotherOwner() {
        when(reviewRepository.findById("r1")).thenReturn(Optional.of(review("asha")));
        when(businessRepository.findById("b1")).thenReturn(Optional.of(business(BusinessStatus.APPROVED, true)));
        User other = new User();
        other.setId("owner2");

        assertThatThrownBy(() -> service.reply(other, "r1", new ReplyRequest("Hi")))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(reviewRepository, never()).save(any());
    }
}
