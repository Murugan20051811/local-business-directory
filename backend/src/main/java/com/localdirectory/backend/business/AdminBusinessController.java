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

    public AdminBusinessController(AdminBusinessService adminBusinessService) {
        this.adminBusinessService = adminBusinessService;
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
        return adminBusinessService.changeStatus(id, request);
    }
}