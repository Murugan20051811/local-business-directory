package com.localdirectory.backend.offer;

import java.time.Instant;

public record PublicOfferResponse(
        String id,
        String title,
        String description,
        boolean studentOnly,
        Instant startDate,
        Instant endDate,
        OfferState state) {

    public static PublicOfferResponse from(Offer o, Instant now) {
        return new PublicOfferResponse(o.getId(), o.getTitle(), o.getDescription(), o.isStudentOnly(),
                o.getStartDate(), o.getEndDate(), OfferResponse.stateOf(o, now));
    }
}