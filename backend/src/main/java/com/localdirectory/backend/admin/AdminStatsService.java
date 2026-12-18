package com.localdirectory.backend.admin;

import com.localdirectory.backend.business.Business;
import com.localdirectory.backend.business.BusinessStatus;
import com.localdirectory.backend.report.Report;
import com.localdirectory.backend.report.ReportStatus;
import com.localdirectory.backend.review.Review;
import com.localdirectory.backend.user.Role;
import com.localdirectory.backend.user.User;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.Map;

@Service
public class AdminStatsService {

    private final MongoTemplate mongoTemplate;

    public AdminStatsService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public AdminStatsResponse getStats() {
        EnumMap<Role, Long> usersByRole = new EnumMap<>(Role.class);
        for (Role role : Role.values()) usersByRole.put(role, 0L);
        aggregateCounts(User.class, Aggregation.newAggregation(
                        Aggregation.group("role").count().as("count")))
                .forEach((key, count) -> usersByRole.put(Role.valueOf(key), count));

        EnumMap<BusinessStatus, Long> businessesByStatus = new EnumMap<>(BusinessStatus.class);
        for (BusinessStatus status : BusinessStatus.values()) businessesByStatus.put(status, 0L);
        aggregateCounts(Business.class, Aggregation.newAggregation(
                        Aggregation.group("status").count().as("count")))
                .forEach((key, count) -> businessesByStatus.put(BusinessStatus.valueOf(key), count));

        long reviewCount = totalCount(Review.class, Aggregation.newAggregation(
                Aggregation.group().count().as("count")));
        long openReportCount = totalCount(Report.class, Aggregation.newAggregation(
                Aggregation.match(Criteria.where("status").is(ReportStatus.OPEN)),
                Aggregation.group().count().as("count")));

        return new AdminStatsResponse(
                Map.copyOf(usersByRole), Map.copyOf(businessesByStatus), reviewCount, openReportCount);
    }

    private Map<String, Long> aggregateCounts(Class<?> entityType, Aggregation aggregation) {
        return mongoTemplate.aggregate(aggregation, entityType, Document.class)
                .getMappedResults()
                .stream()
                .filter(row -> row.get("_id") != null)
                .collect(java.util.stream.Collectors.toMap(
                        row -> row.get("_id").toString(),
                        row -> ((Number) row.get("count")).longValue()));
    }

    private long totalCount(Class<?> entityType, Aggregation aggregation) {
        Document result = mongoTemplate.aggregate(aggregation, entityType, Document.class)
                .getUniqueMappedResult();
        return result == null ? 0 : ((Number) result.get("count")).longValue();
    }
}
