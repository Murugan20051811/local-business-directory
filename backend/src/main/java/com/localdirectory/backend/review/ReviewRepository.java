package com.localdirectory.backend.review;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ReviewRepository extends MongoRepository<Review, String> {

    Page<Review> findByBusinessIdAndHiddenFalse(String businessId, Pageable pageable);

    Optional<Review> findByBusinessIdAndUserId(String businessId, String userId);

    boolean existsByBusinessIdAndUserId(String businessId, String userId);

    Page<Review> findByHidden(boolean hidden, Pageable pageable);
}