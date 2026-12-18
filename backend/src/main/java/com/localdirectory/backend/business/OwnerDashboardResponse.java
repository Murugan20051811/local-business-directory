package com.localdirectory.backend.business;

import java.util.Map;

public record OwnerDashboardResponse(
        long listingCount,
        Map<BusinessStatus, Long> listingsByStatus,
        long offerCount,
        long reviewCount,
        double averageRating) {
}
