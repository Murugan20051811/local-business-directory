package com.localdirectory.backend.business;

import com.localdirectory.backend.category.Category;
import com.localdirectory.backend.category.CategoryRepository;
import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import com.localdirectory.backend.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BusinessServiceTest {

    @Mock
    private BusinessRepository businessRepository;
    @Mock
    private CategoryRepository categoryRepository;

    private BusinessService service;
    private User ravi;

    @BeforeEach
    void setUp() {
        service = new BusinessService(businessRepository, categoryRepository);
        ravi = new User();
        ravi.setId("ravi");

        Category restaurants = new Category();
        restaurants.setSlug("restaurants");
        restaurants.setActive(true);
        lenient().when(categoryRepository.findBySlug("restaurants")).thenReturn(Optional.of(restaurants));
        lenient().when(businessRepository.save(any(Business.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private BusinessRequest request(String name, double lat, double lng) {
        return new BusinessRequest(name, "desc", "restaurants", List.of("pizza"),
                new BusinessRequest.AddressRequest("12 College Road", "Chennai", "TN", "600025"),
                lat, lng, null, null, null, 2,
                List.of(new BusinessRequest.HoursRequest(DayOfWeek.MONDAY, "09:00", "21:00", false)));
    }

    private Business stored(BusinessStatus status) {
        Business b = new Business();
        b.setId("b1");
        b.setOwnerId("ravi");
        b.setStatus(status);
        b.setName("Campus Bites");
        b.setCategorySlug("restaurants");
        b.setAddress(new Address("12 College Road", "Chennai", "TN", "600025"));
        b.setCoordinates(13.0102, 80.2354);
        return b;
    }

    // ---------- create ----------

    @Test
    void create_setsOwnerFromUser_andStartsPending() {
        when(businessRepository.countByOwnerId("ravi")).thenReturn(0L);

        OwnerBusinessResponse response = service.create(ravi, request("Campus Bites", 13.0102, 80.2354));

        assertThat(response.status()).isEqualTo(BusinessStatus.PENDING);
        assertThat(response.latitude()).isEqualTo(13.0102);
        assertThat(response.longitude()).isEqualTo(80.2354);
    }

    @Test
    void create_refusesWhenOwnerIsAtTheCap() {
        when(businessRepository.countByOwnerId("ravi")).thenReturn(10L);

        assertThatThrownBy(() -> service.create(ravi, request("X", 13.0, 80.0)))
                .isInstanceOf(ConflictException.class);

        verify(businessRepository, never()).save(any());
    }

    // ---------- ownership ----------

    @Test
    void getMine_returns404ForAnotherOwnersListing() {
        when(businessRepository.findById("b1")).thenReturn(Optional.of(stored(BusinessStatus.APPROVED)));
        User meena = new User();
        meena.setId("meena");

        assertThatThrownBy(() -> service.getMine(meena, "b1"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------- critical-field rule ----------

    @Test
    void changesCritical_falseForPhoneOnlyAndCosmeticChanges() {
        Business b = stored(BusinessStatus.APPROVED);

        assertThat(BusinessService.changesCriticalFields(b, request("  campus   bites ", 13.0102, 80.2354))).isFalse();
    }

    @Test
    void changesCritical_falseForPinNudgeUnderTolerance() {
        assertThat(BusinessService.changesCriticalFields(
                stored(BusinessStatus.APPROVED), request("Campus Bites", 13.0103, 80.2354))).isFalse();
    }

    @Test
    void changesCritical_trueForRenameAndForRealMove() {
        Business b = stored(BusinessStatus.APPROVED);

        assertThat(BusinessService.changesCriticalFields(b, request("Campus Grill", 13.0102, 80.2354))).isTrue();
        assertThat(BusinessService.changesCriticalFields(b, request("Campus Bites", 13.0200, 80.2354))).isTrue();
    }

    // ---------- status on edit ----------

    @Test
    void update_approvedWithNonCriticalEdit_staysApproved() {
        when(businessRepository.findById("b1")).thenReturn(Optional.of(stored(BusinessStatus.APPROVED)));

        assertThat(service.update(ravi, "b1", request("Campus Bites", 13.0102, 80.2354)).status())
                .isEqualTo(BusinessStatus.APPROVED);
    }

    @Test
    void update_approvedWithCriticalEdit_goesBackToPending() {
        when(businessRepository.findById("b1")).thenReturn(Optional.of(stored(BusinessStatus.APPROVED)));

        assertThat(service.update(ravi, "b1", request("Campus Grill", 13.0102, 80.2354)).status())
                .isEqualTo(BusinessStatus.PENDING);
    }

    @Test
    void update_rejected_isResubmittedAndReasonCleared() {
        Business b = stored(BusinessStatus.REJECTED);
        b.setRejectionReason("Address unclear");
        when(businessRepository.findById("b1")).thenReturn(Optional.of(b));

        OwnerBusinessResponse response = service.update(ravi, "b1", request("Campus Bites", 13.0102, 80.2354));

        assertThat(response.status()).isEqualTo(BusinessStatus.PENDING);
        assertThat(response.rejectionReason()).isNull();
    }

    @Test
    void update_suspended_isRefused() {
        when(businessRepository.findById("b1")).thenReturn(Optional.of(stored(BusinessStatus.SUSPENDED)));

        assertThatThrownBy(() -> service.update(ravi, "b1", request("Campus Bites", 13.0102, 80.2354)))
                .isInstanceOf(ConflictException.class);

        verify(businessRepository, never()).save(any());
    }
}