package com.localdirectory.backend.business;

import com.localdirectory.backend.common.PageResponse;
import com.localdirectory.backend.exception.BadRequestException;
import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class AdminBusinessService {

    private static final int MAX_PAGE_SIZE = 50;

    private final BusinessRepository businessRepository;

    public AdminBusinessService(BusinessRepository businessRepository) {
        this.businessRepository = businessRepository;
    }

    public PageResponse<AdminBusinessResponse> queue(BusinessStatus status, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), MAX_PAGE_SIZE);
        // Oldest first: the listing that has waited longest is reviewed first
        var pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.ASC, "createdAt"));

        return PageResponse.of(businessRepository.findByStatus(status, pageable)
                .map(AdminBusinessResponse::from));
    }

    public AdminBusinessResponse changeStatus(String id, StatusChangeRequest request) {
        Business business = businessRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found: " + id));

        BusinessStatus target = request.status();
        boolean needsReason = target == BusinessStatus.REJECTED || target == BusinessStatus.SUSPENDED;
        String reason = request.reason() == null ? "" : request.reason().trim();

        if (needsReason && reason.isEmpty()) {
            throw new BadRequestException("A reason is required when rejecting or suspending");
        }
        if (!business.getStatus().canMoveTo(target)) {
            throw new ConflictException(
                    "Cannot change status from " + business.getStatus() + " to " + target);
        }

        business.setStatus(target);
        business.setRejectionReason(needsReason ? reason : null);
        return AdminBusinessResponse.from(businessRepository.save(business));
    }
}