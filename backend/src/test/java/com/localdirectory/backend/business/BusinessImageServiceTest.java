package com.localdirectory.backend.business;

import com.localdirectory.backend.exception.BadRequestException;
import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import com.localdirectory.backend.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BusinessImageServiceTest {

    private static final byte[] PNG_SIGNATURE = {
            (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A
    };

    @Mock private BusinessRepository businessRepository;
    @Mock private ImageStorage imageStorage;
    private BusinessImageService service;
    private User owner;

    @BeforeEach
    void setUp() {
        service = new BusinessImageService(businessRepository, imageStorage);
        owner = new User();
        owner.setId("owner1");
    }

    private Business business(List<BusinessImage> images) {
        Business business = new Business();
        business.setId("b1");
        business.setOwnerId("owner1");
        business.setImages(new ArrayList<>(images));
        when(businessRepository.findById("b1")).thenReturn(Optional.of(business));
        lenient().when(businessRepository.save(any(Business.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        return business;
    }

    @Test
    void uploadsImageBasedOnFileContentAndEnforcesEightImageLimit() {
        Business business = business(List.of());
        BusinessImage image = new BusinessImage("https://cdn.example/image.png", "local-business-directory/i1");
        when(imageStorage.upload(PNG_SIGNATURE, "png")).thenReturn(image);
        MockMultipartFile file = new MockMultipartFile("file", "not-an-image.txt", "text/plain", PNG_SIGNATURE);

        assertThat(service.upload(owner, "b1", file)).isEqualTo(image);
        assertThat(business.getImages()).containsExactly(image);
        verify(imageStorage).upload(PNG_SIGNATURE, "png");

        business.setImages(new ArrayList<>(List.of(
                image, image, image, image, image, image, image, image)));
        assertThatThrownBy(() -> service.upload(owner, "b1", file)).isInstanceOf(ConflictException.class);
    }

    @Test
    void rejectsUnsupportedContentAndOversizedFiles() {
        business(List.of());
        MockMultipartFile wrongType = new MockMultipartFile("file", "fake.png", "image/png", "not png".getBytes());
        assertThatThrownBy(() -> service.upload(owner, "b1", wrongType)).isInstanceOf(BadRequestException.class);

        byte[] oversized = new byte[5 * 1024 * 1024 + 1];
        MockMultipartFile tooLarge = new MockMultipartFile("file", "large.png", "image/png", oversized);
        assertThatThrownBy(() -> service.upload(owner, "b1", tooLarge)).isInstanceOf(BadRequestException.class);
    }

    @Test
    void hidesAnotherOwnersBusinessAndDeletesOwnedImageFromBothStores() {
        Business other = business(List.of());
        other.setOwnerId("someone-else");
        MockMultipartFile file = new MockMultipartFile("file", "image.png", "image/png", PNG_SIGNATURE);
        assertThatThrownBy(() -> service.upload(owner, "b1", file)).isInstanceOf(ResourceNotFoundException.class);
        verify(imageStorage, never()).upload(any(), any());

        Business owned = business(new ArrayList<>(List.of(
                new BusinessImage("https://cdn.example/i.png", "folder/i1"))));
        service.delete(owner, "b1", "folder/i1");

        assertThat(owned.getImages()).isEmpty();
        verify(imageStorage).delete("folder/i1");
        verify(businessRepository).save(owned);
    }

    @Test
    void deletingUnknownImageReturnsNotFound() {
        business(List.of());
        assertThatThrownBy(() -> service.delete(owner, "b1", "missing"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
