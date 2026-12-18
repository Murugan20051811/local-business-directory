package com.localdirectory.backend.admin;

import com.localdirectory.backend.business.BusinessStatus;
import com.localdirectory.backend.user.Role;

import java.util.Map;

public record AdminStatsResponse(
        Map<Role, Long> usersByRole,
        Map<BusinessStatus, Long> businessesByStatus,
        long reviewCount,
        long openReportCount) {
}
