package com.localdirectory.backend.business;

import com.localdirectory.backend.user.User;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/owner/businesses/{businessId}/images")
public class BusinessImageController {

    private final BusinessImageService businessImageService;

    public BusinessImageController(BusinessImageService businessImageService) {
        this.businessImageService = businessImageService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BusinessImage upload(@AuthenticationPrincipal User owner,
                                @PathVariable String businessId,
                                @RequestPart("file") MultipartFile file) {
        return businessImageService.upload(owner, businessId, file);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal User owner,
                       @PathVariable String businessId,
                       @RequestParam String publicId) {
        businessImageService.delete(owner, businessId, publicId);
    }
}
