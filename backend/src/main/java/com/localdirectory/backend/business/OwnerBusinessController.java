package com.localdirectory.backend.business;

import com.localdirectory.backend.common.PageResponse;
import com.localdirectory.backend.user.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;

@RestController
@RequestMapping("/api/v1/owner/businesses")
public class OwnerBusinessController {

    private final BusinessService businessService;

    public OwnerBusinessController(BusinessService businessService) {
        this.businessService = businessService;
    }

    @PatchMapping("/{id}/active")
    public OwnerBusinessResponse setActive(@AuthenticationPrincipal User owner,
                                           @PathVariable String id,
                                           @Valid @RequestBody ActiveRequest request) {
        return businessService.setActive(owner, id, request.active());
    }

    @PutMapping("/{id}")
    public OwnerBusinessResponse update(@AuthenticationPrincipal User owner,
                                        @PathVariable String id,
                                        @Valid @RequestBody BusinessRequest request) {
        return businessService.update(owner, id, request);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OwnerBusinessResponse create(@AuthenticationPrincipal User owner,
                                        @Valid @RequestBody BusinessRequest request) {
        return businessService.create(owner, request);
    }

    @GetMapping
    public PageResponse<OwnerBusinessResponse> listMine(@AuthenticationPrincipal User owner,
                                                        @RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "20") int size) {
        return businessService.listMine(owner, page, size);
    }

    @GetMapping("/{id}")
    public OwnerBusinessResponse getMine(@AuthenticationPrincipal User owner, @PathVariable String id) {
        return businessService.getMine(owner, id);
    }
}