package com.localdirectory.backend.business;

import com.localdirectory.backend.offer.OfferRepository;
import com.localdirectory.backend.review.Review;
import com.localdirectory.backend.user.User;
import org.bson.Document;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class OwnerDashboardService {

    private static final int MAX_OWNER_LISTINGS = 10;

    private final BusinessRepository businessRepository;
    private final OfferRepository offerRepository;
    private final MongoTemplate mongoTemplate;

    public OwnerDashboardService(BusinessRepository businessRepository,
                                 OfferRepository offerRepository,
                                 MongoTemplate mongoTemplate) {
        this.businessRepository = businessRepository;
        this.offerRepository = offerRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public OwnerDashboardResponse getDashboard(User owner) {
        EnumMap<BusinessStatus, Long> listingsByStatus = new EnumMap<>(BusinessStatus.class);
        long listingCount = 0;
        for (BusinessStatus status : BusinessStatus.values()) {
            long count = businessRepository.countByOwnerIdAndStatus(owner.getId(), status);
            listingsByStatus.put(status, count);
            listingCount += count;
        }

        List<String> businessIds = businessRepository
                .findByOwnerId(owner.getId(), PageRequest.of(0, MAX_OWNER_LISTINGS))
                .getContent()
                .stream()
                .map(Business::getId)
                .toList();

        if (businessIds.isEmpty()) {
            return new OwnerDashboardResponse(listingCount, Map.copyOf(listingsByStatus), 0, 0, 0.0);
        }

        long offerCount = offerRepository.countByBusinessIdIn(businessIds);
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("businessId").in(businessIds).and("hidden").is(false)),
                Aggregation.group().avg("rating").as("averageRating").count().as("reviewCount"));
        Document result = mongoTemplate.aggregate(aggregation, Review.class, Document.class)
                .getUniqueMappedResult();

        long reviewCount = result == null ? 0 : ((Number) result.get("reviewCount")).longValue();
        double averageRating = result == null
                ? 0.0
                : Math.round(((Number) result.get("averageRating")).doubleValue() * 10.0) / 10.0;

        return new OwnerDashboardResponse(
                listingCount, Map.copyOf(listingsByStatus), offerCount, reviewCount, averageRating);
    }
}
