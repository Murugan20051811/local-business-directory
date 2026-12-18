package com.localdirectory.backend.report;

import java.time.Instant;

public record ReportResponse(
        String id,
        String reporterId,
        ReportTargetType targetType,
        String targetId,
        String reason,
        ReportStatus status,
        String resolvedBy,
        Instant resolvedAt,
        Instant createdAt) {

    public static ReportResponse from(Report report) {
        return new ReportResponse(report.getId(), report.getReporterId(), report.getTargetType(),
                report.getTargetId(), report.getReason(), report.getStatus(), report.getResolvedBy(),
                report.getResolvedAt(), report.getCreatedAt());
    }
}
