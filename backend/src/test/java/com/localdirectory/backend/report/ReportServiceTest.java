package com.localdirectory.backend.report;

import com.localdirectory.backend.business.BusinessRepository;
import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import com.localdirectory.backend.review.ReviewRepository;
import com.localdirectory.backend.user.Role;
import com.localdirectory.backend.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock private ReportRepository reportRepository;
    @Mock private BusinessRepository businessRepository;
    @Mock private ReviewRepository reviewRepository;

    private ReportService service() {
        return new ReportService(reportRepository, businessRepository, reviewRepository);
    }

    private static User reporter() {
        User user = new User();
        user.setId("u1");
        user.setRole(Role.USER);
        return user;
    }

    @Test
    void createsReportForExistingBusiness() {
        when(businessRepository.existsById("b1")).thenReturn(true);
        when(reportRepository.save(any(Report.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReportResponse response = service().create(reporter(),
                new ReportRequest(ReportTargetType.BUSINESS, "b1", "  Incorrect details  "));

        assertThat(response.status()).isEqualTo(ReportStatus.OPEN);
        assertThat(response.reason()).isEqualTo("Incorrect details");
        verify(reportRepository).save(any(Report.class));
    }

    @Test
    void rejectsMissingTargetAndDuplicateReport() {
        when(reviewRepository.existsById("r1")).thenReturn(false);
        assertThatThrownBy(() -> service().create(reporter(),
                new ReportRequest(ReportTargetType.REVIEW, "r1", "Spam")))
                .isInstanceOf(ResourceNotFoundException.class);

        when(businessRepository.existsById("b1")).thenReturn(true);
        when(reportRepository.existsByReporterIdAndTargetTypeAndTargetId(
                "u1", ReportTargetType.BUSINESS, "b1")).thenReturn(true);
        assertThatThrownBy(() -> service().create(reporter(),
                new ReportRequest(ReportTargetType.BUSINESS, "b1", "Spam")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void updatesReportResolutionMetadata() {
        Report report = new Report();
        report.setId("rep1");
        when(reportRepository.findById("rep1")).thenReturn(Optional.of(report));
        when(reportRepository.save(any(Report.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReportResponse response = service().updateStatus("rep1", reporter(), ReportStatus.RESOLVED);

        assertThat(response.status()).isEqualTo(ReportStatus.RESOLVED);
        assertThat(response.resolvedBy()).isEqualTo("u1");
        assertThat(response.resolvedAt()).isNotNull();
    }
}
