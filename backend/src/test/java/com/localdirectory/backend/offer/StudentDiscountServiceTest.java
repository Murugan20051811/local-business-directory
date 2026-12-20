package com.localdirectory.backend.offer;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StudentDiscountServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-14T00:00:00Z");

    private Offer offer(boolean active, boolean studentOnly, String end) {
        Offer o = new Offer();
        o.setActive(active);
        o.setStudentOnly(studentOnly);
        o.setStartDate(Instant.parse("2026-01-01T00:00:00Z"));
        o.setEndDate(Instant.parse(end));
        return o;
    }

    @Test
    void picksTheLatestEndAmongQualifyingOffers() {
        List<Offer> offers = List.of(
                offer(true, true, "2027-06-30T00:00:00Z"),
                offer(true, true, "2027-09-30T00:00:00Z"));

        assertThat(StudentDiscountService.latestEnd(offers, NOW)).isEqualTo(Instant.parse("2027-09-30T00:00:00Z"));
    }

    @Test
    void ignoresInactiveNonStudentAndExpiredOffers() {
        List<Offer> offers = List.of(
                offer(false, true, "2027-12-31T00:00:00Z"),
                offer(true, false, "2027-12-31T00:00:00Z"),
                offer(true, true, "2026-12-01T00:00:00Z"),
                offer(true, true, "2027-03-01T00:00:00Z"));

        assertThat(StudentDiscountService.latestEnd(offers, NOW)).isEqualTo(Instant.parse("2027-03-01T00:00:00Z"));
    }

    @Test
    void returnsNullWhenNothingQualifies() {
        assertThat(StudentDiscountService.latestEnd(List.of(), NOW)).isNull();
        assertThat(StudentDiscountService.latestEnd(List.of(offer(true, false, "2027-12-31T00:00:00Z")), NOW)).isNull();
    }

    @Test
    void anOfferEndingExactlyNowDoesNotCount() {
        assertThat(StudentDiscountService.latestEnd(List.of(offer(true, true, "2026-12-14T00:00:00Z")), NOW)).isNull();
    }

    @Test
    void upcomingOfferDoesNotCountTowardTheDiscountFlag() {
        Offer upcoming = offer(true, true, "2027-06-30T00:00:00Z");
        upcoming.setStartDate(Instant.parse("2026-12-15T00:00:00Z"));

        assertThat(StudentDiscountService.latestEnd(List.of(upcoming), NOW)).isNull();
    }
}