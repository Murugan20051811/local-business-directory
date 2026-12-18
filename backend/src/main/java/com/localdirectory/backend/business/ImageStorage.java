package com.localdirectory.backend.business;

public interface ImageStorage {

    BusinessImage upload(byte[] content, String format);

    void delete(String publicId);
}
