package com.localdirectory.backend.offer;

import com.localdirectory.backend.business.Business;
import com.localdirectory.backend.business.BusinessRepository;
import com.localdirectory.backend.business.BusinessStatus;
import com.localdirectory.backend.exception.BadRequestException;
import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import com.localdirectory.backend.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OfferServiceTest {

    @Mock private OfferRepository offerRepository;
    @Mock private BusinessRepository businessRepository;
    @Mock private StudentDiscountService studentDiscountService;

    private OfferService service;
    private User ravi;
    private User other;

    @BeforeEach
    void setUp() {
        service = new OfferService(offerRepository, businessRepository, studentDiscountService);
        ravi = new User();
        ravi.setId("ravi");
        other = new User();
        other.setId("owner2");
        lenient().when(offerRepository.save(any(Offer.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private Business business(BusinessStatus status, boolean active) {
        Business b = new Business();
        b.setId("b1");
        b.setOwnerId("ravi");
        b.setStatus(status);
        b.setActive(active);
        return b;
    }

    private Offer offer(String id, boolean active, Instant start, Instant end) {
        Offer o = new Offer();
        o.setId(id);
        o.setBusinessId("b1");
        o.setTitle(id);
        o.setActive(active);
        o.setStartDate(start);
        o.setEndDate(end);
        return o;
    }

    private OfferRequest request(Instant start, Instant end) {
        return new OfferRequest("  Student Lunch  ", "  10% off ", true, start, end);
    }

    private void ownBusiness() {
        when(businessRepository.findById("b1")).thenReturn(Optional.of(business(BusinessStatus.APPROVED, true)));
    }

    @Test
    void create_trimsSavesAndRecomputes() {
        ownBusiness();
        Instant now = Instant.now();

        OfferResponse response = service.create(ravi, "b1",
                request(now.minus(1, ChronoUnit.DAYS), now.plus(30, ChronoUnit.DAYS)));

        assertThat(response.title()).isEqualTo("Student Lunch");
        assertThat(response.description()).isEqualTo("10% off");
        assertThat(response.state()).isEqualTo(OfferState.LIVE);
        verify(studentDiscountService).recompute("b1");
    }

    @Test
    void create_returns404ForAnotherOwner() {
        ownBusiness();
        Instant now = Instant.now();

        assertThatThrownBy(() -> service.create(other, "b1", request(now, now.plus(5, ChronoUnit.DAYS))))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(offerRepository, never()).save(any());
        verify(studentDiscountService, never()).recompute(any());
    }

    @Test
    void create_rejectsEndBeforeStart() {
        ownBusiness();
        Instant now = Instant.now();

        assertThatThrownBy(() -> service.create(ravi, "b1",
                request(now.plus(10, ChronoUnit.DAYS), now.plus(1, ChronoUnit.DAYS))))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void create_rejectsAnOfferThatAlreadyEnded() {
        ownBusiness();
        Instant now = Instant.now();

        assertThatThrownBy(() -> service.create(ravi, "b1",
                request(now.minus(20, ChronoUnit.DAYS), now.minus(1, ChronoUnit.DAYS))))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void create_refusesWhenTheCapIsReached() {
        ownBusiness();
        when(offerRepository.countByBusinessId("b1")).thenReturn(20L);
        Instant now = Instant.now();

        assertThatThrownBy(() -> service.create(ravi, "b1", request(now, now.plus(5, ChronoUnit.DAYS))))
                .isInstanceOf(ConflictException.class);
        verify(offerRepository, never()).save(any());
    }

    @Test
    void update_allowsAPastEndDate_andRecomputes() {
        Instant now = Instant.now();
        Offer existing = offer("o1", true, now.minus(10, ChronoUnit.DAYS), now.plus(10, ChronoUnit.DAYS));
        when(offerRepository.findById("o1")).thenReturn(Optional.of(existing));
        ownBusiness();

        OfferResponse response = service.update(ravi, "o1",
                request(now.minus(30, ChronoUnit.DAYS), now.minus(5, ChronoUnit.DAYS)));

        assertThat(response.state()).isEqualTo(OfferState.EXPIRED);
        verify(studentDiscountService).recompute("b1");
    }

    @Test
    void update_returns404ForAnotherOwner() {
        Instant now = Instant.now();
        when(offerRepository.findById("o1")).thenReturn(Optional.of(offer("o1", true, now, now.plus(5, ChronoUnit.DAYS))));
        ownBusiness();

        assertThatThrownBy(() -> service.update(other, "o1", request(now, now.plus(5, ChronoUnit.DAYS))))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(offerRepository, never()).save(any());
    }

    @Test
    void setActive_savesAndRecomputes() {
        Instant now = Instant.now();
        Offer existing = offer("o1", true, now.minus(1, ChronoUnit.DAYS), now.plus(5, ChronoUnit.DAYS));
        when(offerRepository.findById("o1")).thenReturn(Optional.of(existing));
        ownBusiness();

        OfferResponse response = service.setActive(ravi, "o1", false);

        assertThat(response.active()).isFalse();
        assertThat(response.state()).isEqualTo(OfferState.INACTIVE);
        verify(studentDiscountService).recompute("b1");
    }

    @Test
    void delete_removesAndRecomputesWithTheBusinessId() {
        Instant now = Instant.now();
        Offer existing = offer("o1", true, now, now.plus(5, ChronoUnit.DAYS));
        when(offerRepository.findById("o1")).thenReturn(Optional.of(existing));
        ownBusiness();

        service.delete(ravi, "o1");

        verify(offerRepository).delete(existing);
        verify(studentDiscountService).recompute("b1");
    }

    @Test
    void listPublic_returns404ForNonPublicBusiness() {
        when(businessRepository.findById("b1")).thenReturn(Optional.of(business(BusinessStatus.PENDING, true)));

        assertThatThrownBy(() -> service.listPublic("b1")).isInstanceOf(ResourceNotFoundException.class);
        verify(offerRepository, never()).findByBusinessIdAndActiveTrue(any());
    }

    @Test
    void listPublic_ordersLiveThenUpcomingThenExpired() {
        Instant now = Instant.now();
        when(businessRepository.findById("b1")).thenReturn(Optional.of(business(BusinessStatus.APPROVED, true)));
        when(offerRepository.findByBusinessIdAndActiveTrue("b1")).thenReturn(List.of(
                offer("expired", true, now.minus(20, ChronoUnit.DAYS), now.minus(2, ChronoUnit.DAYS)),
                offer("upcoming", true, now.plus(5, ChronoUnit.DAYS), now.plus(9, ChronoUnit.DAYS)),
                offer("live", true, now.minus(1, ChronoUnit.DAYS), now.plus(9, ChronoUnit.DAYS))));

        List<PublicOfferResponse> result = service.listPublic("b1");

        assertThat(result).extracting(PublicOfferResponse::id).containsExactly("live", "upcoming", "expired");
        assertThat(result).extracting(PublicOfferResponse::state)
                .containsExactly(OfferState.LIVE, OfferState.UPCOMING, OfferState.EXPIRED);
    }
}