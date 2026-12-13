package com.localdirectory.backend.business;

import com.localdirectory.backend.exception.BadRequestException;
import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminBusinessServiceTest {

    @Mock
    private BusinessRepository businessRepository;

    private AdminBusinessService service;

    @BeforeEach
    void setUp() {
        service = new AdminBusinessService(businessRepository);
        lenient().when(businessRepository.save(any(Business.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private void storedWithStatus(BusinessStatus status, String reason) {
        Business b = new Business();
        b.setId("b1");
        b.setStatus(status);
        b.setRejectionReason(reason);
        b.setCoordinates(13.0, 80.0);
        when(businessRepository.findById("b1")).thenReturn(Optional.of(b));
    }

    @Test
    void approve_fromPending_works() {
        storedWithStatus(BusinessStatus.PENDING, null);

        assertThat(service.changeStatus("b1", new StatusChangeRequest(BusinessStatus.APPROVED, null)).status())
                .isEqualTo(BusinessStatus.APPROVED);
    }

    @Test
    void approve_clearsEarlierReason() {
        storedWithStatus(BusinessStatus.SUSPENDED, "Reported by users");

        assertThat(service.changeStatus("b1", new StatusChangeRequest(BusinessStatus.APPROVED, null)).rejectionReason())
                .isNull();
    }

    @Test
    void reject_requiresReason_andSavesNothingWithout() {
        storedWithStatus(BusinessStatus.PENDING, null);

        assertThatThrownBy(() -> service.changeStatus("b1", new StatusChangeRequest(BusinessStatus.REJECTED, "  ")))
                .isInstanceOf(BadRequestException.class);

        verify(businessRepository, never()).save(any());
    }

    @Test
    void suspend_withReason_storesTheReason() {
        storedWithStatus(BusinessStatus.APPROVED, null);

        AdminBusinessResponse r = service.changeStatus("b1",
                new StatusChangeRequest(BusinessStatus.SUSPENDED, " Reported by users "));

        assertThat(r.status()).isEqualTo(BusinessStatus.SUSPENDED);
        assertThat(r.rejectionReason()).isEqualTo("Reported by users");
    }

    @Test
    void illegalMoves_return409() {
        storedWithStatus(BusinessStatus.APPROVED, null);

        assertThatThrownBy(() -> service.changeStatus("b1", new StatusChangeRequest(BusinessStatus.APPROVED, null)))
                .isInstanceOf(ConflictException.class);
        assertThatThrownBy(() -> service.changeStatus("b1", new StatusChangeRequest(BusinessStatus.PENDING, null)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void unknownBusiness_returns404() {
        when(businessRepository.findById("nope")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.changeStatus("nope", new StatusChangeRequest(BusinessStatus.APPROVED, null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}