package com.localdirectory.backend.business;

import com.localdirectory.backend.common.PageResponse;
import com.localdirectory.backend.exception.BadRequestException;
import org.bson.Document;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class NearbyBusinessService {

    static final double MIN_RADIUS_KM = 0.1;
    static final double MAX_RADIUS_KM = 50;
    private static final int MAX_PAGE_SIZE = 50;

    private final MongoTemplate mongoTemplate;

    public NearbyBusinessService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public PageResponse<NearbyBusiness> search(double lat, double lng, double radiusKm,
                                               BusinessFilter filter, int page, int size) {
        validateLocation(lat, lng, radiusKm);

        Instant now = Instant.now();
        Criteria criteria = PublicBusinessService.buildCriteria(filter, now);   // starts with publicOnly()
        addKeyword(criteria, filter.q());

        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), MAX_PAGE_SIZE);

        Document geoNear = geoNearStage(lat, lng, radiusKm, criteria);
        AggregationOperation geoNearOperation = context -> geoNear;

        // Total: same $geoNear stage, then count
        Aggregation countAggregation = Aggregation.newAggregation(
                geoNearOperation, Aggregation.count().as("total"));
        Document countDoc = mongoTemplate.aggregate(countAggregation, Business.class, Document.class)
                .getUniqueMappedResult();
        long total = countDoc == null ? 0 : ((Number) countDoc.get("total")).longValue();

        Aggregation aggregation = Aggregation.newAggregation(
                geoNearOperation,
                Aggregation.skip((long) safePage * safeSize),
                Aggregation.limit(safeSize));

        List<Document> docs = mongoTemplate.aggregate(aggregation, Business.class, Document.class)
                .getMappedResults();

        List<NearbyBusiness> content = docs.stream().map(doc -> {
            Business b = mongoTemplate.getConverter().read(Business.class, doc);
            double metres = ((Number) doc.get("distanceMeters")).doubleValue();
            return new NearbyBusiness(BusinessSummary.from(b, now), Math.round(metres));
        }).toList();

        return PageResponse.of(new PageImpl<>(content, PageRequest.of(safePage, safeSize), total));
    }

    /** $geoNear written out by hand: coordinates are [longitude, latitude], maxDistance is in metres. */
    static Document geoNearStage(double lat, double lng, double radiusKm, Criteria criteria) {
        return new Document("$geoNear", new Document()
                .append("near", new Document("type", "Point").append("coordinates", List.of(lng, lat)))
                .append("distanceField", "distanceMeters")
                .append("maxDistance", radiusKm * 1000)
                .append("spherical", true)
                .append("query", new Query(criteria).getQueryObject()));
    }

    /** Escaped "contains" match on name and tags. The radius keeps the candidate set small. */
    static void addKeyword(Criteria criteria, String q) {
        String text = PublicBusinessService.normalizeText(q);
        if (text == null) {
            return;
        }
        String regex = Pattern.quote(text.toLowerCase(Locale.ROOT));
        criteria.orOperator(
                Criteria.where("nameLower").regex(regex),
                Criteria.where("tags").regex(regex));
    }

    static void validateLocation(double lat, double lng, double radiusKm) {
        if (Double.isNaN(lat) || lat < -90 || lat > 90) {
            throw new BadRequestException("lat must be between -90 and 90");
        }
        if (Double.isNaN(lng) || lng < -180 || lng > 180) {
            throw new BadRequestException("lng must be between -180 and 180");
        }
        if (Double.isNaN(radiusKm) || radiusKm < MIN_RADIUS_KM || radiusKm > MAX_RADIUS_KM) {
            throw new BadRequestException("radiusKm must be between 0.1 and 50");
        }
    }
}