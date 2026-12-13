package com.localdirectory.backend.business;

import com.localdirectory.backend.common.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@RestController
@RequestMapping("/api/v1/businesses")
public class PublicBusinessController {

    private final PublicBusinessService publicBusinessService;

    public PublicBusinessController(PublicBusinessService publicBusinessService) {
        this.publicBusinessService = publicBusinessService;
    }

    @GetMapping("/{id}")
    public BusinessDetail getOne(@PathVariable String id) {
        return publicBusinessService.getPublic(id);
    }

    @GetMapping
    public PageResponse<BusinessSummary> search(@RequestParam(required = false) String q,
                                                @RequestParam(required = false) String category,
                                                @RequestParam(required = false) Integer minPrice,
                                                @RequestParam(required = false) Integer maxPrice,
                                                @RequestParam(required = false) Double minRating,
                                                @RequestParam(defaultValue = "false") boolean studentDiscount,
                                                @RequestParam(required = false) String sort,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size) {
        BusinessFilter filter = new BusinessFilter(q, category, minPrice, maxPrice, minRating, studentDiscount, sort);
        return publicBusinessService.search(filter, page, size);
    }

    @GetMapping("/suggest")
    public List<BusinessSuggestion> suggest(@RequestParam(required = false) String q) {
        return publicBusinessService.suggest(q);
    }
}