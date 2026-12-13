package com.localdirectory.backend.business;

import com.localdirectory.backend.common.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/businesses")
public class PublicBusinessController {

    private final PublicBusinessService publicBusinessService;

    public PublicBusinessController(PublicBusinessService publicBusinessService) {
        this.publicBusinessService = publicBusinessService;
    }

    @GetMapping
    public PageResponse<BusinessSummary> search(@RequestParam(required = false) String category,
                                                @RequestParam(required = false) Integer minPrice,
                                                @RequestParam(required = false) Integer maxPrice,
                                                @RequestParam(required = false) Double minRating,
                                                @RequestParam(defaultValue = "false") boolean studentDiscount,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size) {
        BusinessFilter filter = new BusinessFilter(category, minPrice, maxPrice, minRating, studentDiscount);
        return publicBusinessService.search(filter, page, size);
    }
}