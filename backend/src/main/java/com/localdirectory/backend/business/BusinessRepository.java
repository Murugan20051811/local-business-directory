package com.localdirectory.backend.business;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BusinessRepository extends MongoRepository<Business, String> {

    Page<Business> findByOwnerId(String ownerId, Pageable pageable);

    long countByOwnerId(String ownerId);

    long countByOwnerIdAndStatus(String ownerId, BusinessStatus status);

    Page<Business> findByStatus(BusinessStatus status, Pageable pageable);

    long countByStatus(BusinessStatus status);

    boolean existsByCategorySlug(String categorySlug);
}