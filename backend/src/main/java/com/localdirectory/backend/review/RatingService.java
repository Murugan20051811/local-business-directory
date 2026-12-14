package com.localdirectory.backend.review;

import com.localdirectory.backend.business.Business;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
public class RatingService {

    private final MongoTemplate mongoTemplate;

    public RatingService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    /** Recomputes from the visible reviews, so the stored numbers can always heal themselves. */
    public void recalculate(String businessId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("businessId").is(businessId).and("hidden").is(false)),
                Aggregation.group().avg("rating").as("average").count().as("count"));

        Document result = mongoTemplate.aggregate(aggregation, Review.class, Document.class)
                .getUniqueMappedResult();

        double average = 0.0;
        int count = 0;
        if (result != null) {
            average = roundOneDecimal(((Number) result.get("average")).doubleValue());
            count = ((Number) result.get("count")).intValue();
        }

        mongoTemplate.updateFirst(
                new Query(Criteria.where("_id").is(businessId)),
                new Update().set("averageRating", average).set("reviewCount", count),
                Business.class);
    }

    static double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
