package com.localdirectory.backend.business;

import com.localdirectory.backend.offer.OfferRepository;
import com.localdirectory.backend.review.Review;
import com.localdirectory.backend.user.User;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OwnerDashboardServiceTest {

    @Test
    void dashboardCountsOnlyAuthenticatedOwnersListingsAndReviews() {
        BusinessRepository businessRepository = mock(BusinessRepository.class);
        OfferRepository offerRepository = mock(OfferRepository.class);
        MongoTemplate mongoTemplate = mock(MongoTemplate.class);
        OwnerDashboardService service = new OwnerDashboardService(
                businessRepository, offerRepository, mongoTemplate);
        User ravi = new User();
        ravi.setId("ravi");

        Business approved = new Business();
        approved.setId("ravi-business");
        approved.setOwnerId("ravi");
        Business pending = new Business();
        pending.setId("ravi-pending");
        pending.setOwnerId("ravi");
        when(businessRepository.countByOwnerIdAndStatus("ravi", BusinessStatus.APPROVED)).thenReturn(1L);
        when(businessRepository.countByOwnerIdAndStatus("ravi", BusinessStatus.PENDING)).thenReturn(1L);
        when(businessRepository.findByOwnerId(eq("ravi"), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(approved, pending)));
        when(offerRepository.countByBusinessIdIn(List.of("ravi-business", "ravi-pending"))).thenReturn(3L);

        Document aggregate = new Document("reviewCount", 4L).append("averageRating", 4.25);
        @SuppressWarnings("unchecked")
        AggregationResults<Document> results = mock(AggregationResults.class);
        when(results.getUniqueMappedResult()).thenReturn(aggregate);
        when(mongoTemplate.aggregate(any(Aggregation.class), eq(Review.class), eq(Document.class)))
                .thenReturn(results);

        OwnerDashboardResponse response = service.getDashboard(ravi);

        assertThat(response.listingCount()).isEqualTo(2);
        assertThat(response.listingsByStatus())
                .containsEntry(BusinessStatus.APPROVED, 1L)
                .containsEntry(BusinessStatus.PENDING, 1L)
                .containsEntry(BusinessStatus.REJECTED, 0L)
                .containsEntry(BusinessStatus.SUSPENDED, 0L);
        assertThat(response.offerCount()).isEqualTo(3);
        assertThat(response.reviewCount()).isEqualTo(4);
        assertThat(response.averageRating()).isEqualTo(4.3);
        verify(businessRepository).findByOwnerId(eq("ravi"), any(PageRequest.class));
        verify(offerRepository).countByBusinessIdIn(List.of("ravi-business", "ravi-pending"));
    }
}
