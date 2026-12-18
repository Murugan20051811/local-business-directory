package com.localdirectory.backend.admin;

import com.localdirectory.backend.business.Business;
import com.localdirectory.backend.business.BusinessStatus;
import com.localdirectory.backend.report.Report;
import com.localdirectory.backend.review.Review;
import com.localdirectory.backend.user.Role;
import com.localdirectory.backend.user.User;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminStatsServiceTest {

    @Test
    void aggregatesRoleAndStatusCountsAndReviewAndOpenReportTotals() {
        MongoTemplate mongoTemplate = mock(MongoTemplate.class);
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(User.class), eq(Document.class)))
                .thenReturn(results(List.of(
                        new Document("_id", "USER").append("count", 4L),
                        new Document("_id", "OWNER").append("count", 2L))));
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(Business.class), eq(Document.class)))
                .thenReturn(results(List.of(
                        new Document("_id", "PENDING").append("count", 3L),
                        new Document("_id", "APPROVED").append("count", 5L))));
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(Review.class), eq(Document.class)))
                .thenReturn(results(List.of(new Document("count", 12L))));
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(Report.class), eq(Document.class)))
                .thenReturn(results(List.of(new Document("count", 2L))));

        AdminStatsResponse stats = new AdminStatsService(mongoTemplate).getStats();

        assertEquals(4L, stats.usersByRole().get(Role.USER));
        assertEquals(2L, stats.usersByRole().get(Role.OWNER));
        assertEquals(0L, stats.usersByRole().get(Role.ADMIN));
        assertEquals(3L, stats.businessesByStatus().get(BusinessStatus.PENDING));
        assertEquals(5L, stats.businessesByStatus().get(BusinessStatus.APPROVED));
        assertEquals(0L, stats.businessesByStatus().get(BusinessStatus.REJECTED));
        assertEquals(12L, stats.reviewCount());
        assertEquals(2L, stats.openReportCount());
    }

    private static AggregationResults<Document> results(List<Document> documents) {
        return new AggregationResults<>(documents, new Document());
    }
}
