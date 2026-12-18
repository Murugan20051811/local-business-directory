package com.localdirectory.backend.offer;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

public interface OfferRepository extends MongoRepository<Offer, String> {

    List<Offer> findByBusinessIdOrderByEndDateDesc(String businessId);

    List<Offer> findByBusinessIdAndActiveTrue(String businessId);

    long countByBusinessId(String businessId);

    long countByBusinessIdIn(Collection<String> businessIds);

    /** Used to recompute Business.studentDiscountValidUntil after any offer change. */
    List<Offer> findByBusinessIdAndActiveTrueAndStudentOnlyTrueAndEndDateAfter(
            String businessId, Instant now);
}