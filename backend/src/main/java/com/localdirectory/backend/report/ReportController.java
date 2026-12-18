package com.localdirectory.backend.report;

import com.localdirectory.backend.common.PageResponse;
import com.localdirectory.backend.user.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/api/v1/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public ReportResponse create(@AuthenticationPrincipal User user, @Valid @RequestBody ReportRequest request) {
        return reportService.create(user, request);
    }

    @GetMapping("/api/v1/admin/reports")
    public PageResponse<ReportResponse> list(
            @RequestParam(defaultValue = "OPEN") ReportStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return reportService.list(status, page, size);
    }

    @PatchMapping("/api/v1/admin/reports/{id}")
    public ReportResponse updateStatus(@PathVariable String id, @AuthenticationPrincipal User user,
                                       @Valid @RequestBody ReportStatusRequest request) {
        return reportService.updateStatus(id, user, request.status());
    }
}
