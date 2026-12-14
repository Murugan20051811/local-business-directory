package com.localdirectory.backend.offer;

import java.time.Instant;

public record OfferResponse(
        String id,
        String title,
        String description,
        boolean studentOnly,
        Instant startDate,
        Instant endDate,
        boolean active,
        OfferState state) {

    public static OfferResponse from(Offer o, Instant now) {
        return new OfferResponse(o.getId(), o.getTitle(), o.getDescription(), o.isStudentOnly(),
                o.getStartDate(), o.getEndDate(), o.isActive(), stateOf(o, now));
    }

    static OfferState stateOf(Offer o, Instant now) {
        if (!o.isActive()) return OfferState.INACTIVE;
        if (now.isBefore(o.getStartDate())) return OfferState.UPCOMING;
        if (now.isBefore(o.getEndDate())) return OfferState.LIVE;
        return OfferState.EXPIRED;
    }
}
