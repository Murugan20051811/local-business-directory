package com.localdirectory.backend.report;

import jakarta.validation.constraints.NotNull;

public record ReportStatusRequest(@NotNull ReportStatus status) {
}
