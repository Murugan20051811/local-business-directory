package com.localdirectory.backend.business;

/** publicId is Cloudinary's identifier, needed later to delete the image (Phase 14). */
public record BusinessImage(String url, String publicId) {
}