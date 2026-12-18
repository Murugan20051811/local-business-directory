package com.localdirectory.backend.business;

import com.localdirectory.backend.exception.BadRequestException;
import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import com.localdirectory.backend.user.User;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;

@Service
public class BusinessImageService {

    private static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;
    private static final int MAX_IMAGES_PER_BUSINESS = 8;

    private final BusinessRepository businessRepository;
    private final ImageStorage imageStorage;

    public BusinessImageService(BusinessRepository businessRepository, ImageStorage imageStorage) {
        this.businessRepository = businessRepository;
        this.imageStorage = imageStorage;
    }

    public BusinessImage upload(User owner, String businessId, MultipartFile file) {
        Business business = ownedBusiness(owner, businessId);
        if (file.isEmpty()) throw new BadRequestException("An image file is required");
        if (file.getSize() > MAX_IMAGE_SIZE) throw new BadRequestException("Image must be no larger than 5 MB");

        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException e) {
            throw new BadRequestException("Could not read the uploaded image");
        }

        String format = detectFormat(content);
        if (format == null) throw new BadRequestException("Only JPEG, PNG, and WebP images are supported");

        if (business.getImages() == null) business.setImages(new ArrayList<>());
        if (business.getImages().size() >= MAX_IMAGES_PER_BUSINESS) {
            throw new ConflictException("A business can have at most 8 images");
        }

        BusinessImage image = imageStorage.upload(content, format);
        business.getImages().add(image);
        businessRepository.save(business);
        return image;
    }

    public void delete(User owner, String businessId, String publicId) {
        Business business = ownedBusiness(owner, businessId);
        if (business.getImages() == null) throw new ResourceNotFoundException("Image not found");
        BusinessImage image = business.getImages().stream()
                .filter(item -> item.publicId().equals(publicId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Image not found"));

        imageStorage.delete(image.publicId());
        business.getImages().remove(image);
        businessRepository.save(business);
    }

    private Business ownedBusiness(User owner, String businessId) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
        if (!business.getOwnerId().equals(owner.getId())) {
            throw new ResourceNotFoundException("Business not found");
        }
        return business;
    }

    private String detectFormat(byte[] content) {
        if (content.length >= 3 && (content[0] & 0xFF) == 0xFF
                && (content[1] & 0xFF) == 0xD8 && (content[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (content.length >= 8 && (content[0] & 0xFF) == 0x89
                && content[1] == 'P' && content[2] == 'N' && content[3] == 'G'
                && (content[4] & 0xFF) == 0x0D && (content[5] & 0xFF) == 0x0A
                && (content[6] & 0xFF) == 0x1A && (content[7] & 0xFF) == 0x0A) {
            return "png";
        }
        if (content.length >= 12 && content[0] == 'R' && content[1] == 'I'
                && content[2] == 'F' && content[3] == 'F'
                && content[8] == 'W' && content[9] == 'E'
                && content[10] == 'B' && content[11] == 'P') {
            return "webp";
        }
        return null;
    }
}
