package com.localdirectory.backend.offer;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class OfferStateTest {

    private static final Instant START = Instant.parse("2026-12-10T00:00:00Z");
    private static final Instant END = Instant.parse("2026-12-20T00:00:00Z");

    private Offer offer(boolean active) {
        Offer o = new Offer();
        o.setActive(active);
        o.setStartDate(START);
        o.setEndDate(END);
        return o;
    }

    @Test
    void inactiveWinsOverDates() {
        assertThat(OfferResponse.stateOf(offer(false), Instant.parse("2026-12-15T00:00:00Z")))
                .isEqualTo(OfferState.INACTIVE);
    }

    @Test
    void beforeStartIsUpcoming() {
        assertThat(OfferResponse.stateOf(offer(true), START.minusSeconds(1))).isEqualTo(OfferState.UPCOMING);
    }

    @Test
    void startInstantIsLive_andEndInstantIsExpired() {
        assertThat(OfferResponse.stateOf(offer(true), START)).isEqualTo(OfferState.LIVE);
        assertThat(OfferResponse.stateOf(offer(true), END.minusSeconds(1))).isEqualTo(OfferState.LIVE);
        assertThat(OfferResponse.stateOf(offer(true), END)).isEqualTo(OfferState.EXPIRED);
    }

    @Test
    void rankPutsLiveFirstThenUpcomingThenExpired() {
        assertThat(OfferService.rank(OfferState.LIVE)).isLessThan(OfferService.rank(OfferState.UPCOMING));
        assertThat(OfferService.rank(OfferState.UPCOMING)).isLessThan(OfferService.rank(OfferState.EXPIRED));
    }
}