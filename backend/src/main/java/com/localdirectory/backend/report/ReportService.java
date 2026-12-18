package com.localdirectory.backend.report;

import com.localdirectory.backend.business.BusinessRepository;
import com.localdirectory.backend.common.PageResponse;
import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import com.localdirectory.backend.review.ReviewRepository;
import com.localdirectory.backend.user.User;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final BusinessRepository businessRepository;
    private final ReviewRepository reviewRepository;

    public ReportService(ReportRepository reportRepository, BusinessRepository businessRepository,
                         ReviewRepository reviewRepository) {
        this.reportRepository = reportRepository;
        this.businessRepository = businessRepository;
        this.reviewRepository = reviewRepository;
    }

    public ReportResponse create(User reporter, ReportRequest request) {
        boolean targetExists = switch (request.targetType()) {
            case BUSINESS -> businessRepository.existsById(request.targetId());
            case REVIEW -> reviewRepository.existsById(request.targetId());
        };
        if (!targetExists) throw new ResourceNotFoundException("Report target not found");
        if (reportRepository.existsByReporterIdAndTargetTypeAndTargetId(
                reporter.getId(), request.targetType(), request.targetId())) {
            throw new ConflictException("You have already reported this item");
        }

        Report report = new Report();
        report.setReporterId(reporter.getId());
        report.setTargetType(request.targetType());
        report.setTargetId(request.targetId());
        report.setReason(request.reason().trim());
        return ReportResponse.from(reportRepository.save(report));
    }

    public PageResponse<ReportResponse> list(ReportStatus status, int page, int size) {
        var pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.of(reportRepository.findByStatus(status, pageable).map(ReportResponse::from));
    }

    public ReportResponse updateStatus(String id, User admin, ReportStatus status) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found: " + id));
        report.setStatus(status);
        if (status == ReportStatus.OPEN) {
            report.setResolvedBy(null);
            report.setResolvedAt(null);
        } else {
            report.setResolvedBy(admin.getId());
            report.setResolvedAt(Instant.now());
        }
        return ReportResponse.from(reportRepository.save(report));
    }
}
