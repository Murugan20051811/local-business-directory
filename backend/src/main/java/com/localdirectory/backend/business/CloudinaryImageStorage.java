package com.localdirectory.backend.business;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;

@Service
public class CloudinaryImageStorage implements ImageStorage {

    private final Cloudinary cloudinary;

    public CloudinaryImageStorage(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    @Override
    @SuppressWarnings("unchecked")
    public BusinessImage upload(byte[] content, String format) {
        try {
            Map<String, Object> result = cloudinary.uploader().upload(content,
                    ObjectUtils.asMap("resource_type", "image", "folder", "local-business-directory",
                            "format", format));
            return new BusinessImage(result.get("secure_url").toString(), result.get("public_id").toString());
        } catch (IOException e) {
            throw new IllegalStateException("Cloudinary image upload failed", e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void delete(String publicId) {
        try {
            Map<String, Object> result = cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            if (!"ok".equals(result.get("result"))) {
                throw new IllegalStateException("Cloudinary image deletion was not confirmed");
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cloudinary image deletion failed", e);
        }
    }
}
