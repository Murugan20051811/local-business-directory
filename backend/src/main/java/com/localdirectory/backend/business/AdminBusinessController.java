package com.localdirectory.backend.business;

import com.localdirectory.backend.common.PageResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/businesses")
public class AdminBusinessController {

    private final AdminBusinessService adminBusinessService;
    private final BusinessStatusNotifier businessStatusNotifier;

    public AdminBusinessController(AdminBusinessService adminBusinessService,
                                   BusinessStatusNotifier businessStatusNotifier) {
        this.adminBusinessService = adminBusinessService;
        this.businessStatusNotifier = businessStatusNotifier;
    }

    @GetMapping
    public PageResponse<AdminBusinessResponse> queue(@RequestParam(defaultValue = "PENDING") BusinessStatus status,
                                                     @RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "20") int size) {
        return adminBusinessService.queue(status, page, size);
    }

    @PatchMapping("/{id}/status")
    public AdminBusinessResponse changeStatus(@PathVariable String id,
                                              @Valid @RequestBody StatusChangeRequest request) {
        AdminBusinessResponse response = adminBusinessService.changeStatus(id, request);
        businessStatusNotifier.notifyStatus(response.ownerId(), response.name(),
                response.status(), response.rejectionReason());
        return response;
    }
}