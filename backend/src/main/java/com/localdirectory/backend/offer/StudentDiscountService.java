package com.localdirectory.backend.offer;

import com.localdirectory.backend.business.Business;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
public class StudentDiscountService {

    private final OfferRepository offerRepository;
    private final MongoTemplate mongoTemplate;

    public StudentDiscountService(OfferRepository offerRepository, MongoTemplate mongoTemplate) {
        this.offerRepository = offerRepository;
        this.mongoTemplate = mongoTemplate;
    }

    /** Derives the value from the offers, so it can always heal itself. */
    public void recompute(String businessId) {
        Instant latest = latestEnd(offerRepository.findByBusinessIdOrderByEndDateDesc(businessId), Instant.now());

        mongoTemplate.updateFirst(
                new Query(Criteria.where("_id").is(businessId)),
                new Update().set("studentDiscountValidUntil", latest),
                Business.class);
    }

    /** Latest end date among active, student-only, not-yet-expired offers, or null. */
    static Instant latestEnd(List<Offer> offers, Instant now) {
        return offers.stream()
                .filter(Offer::isActive)
                .filter(Offer::isStudentOnly)
                .filter(offer -> !offer.getStartDate().isAfter(now))
                .map(Offer::getEndDate)
                .filter(end -> end.isAfter(now))
                .max(Comparator.naturalOrder())
                .orElse(null);
    }
}
