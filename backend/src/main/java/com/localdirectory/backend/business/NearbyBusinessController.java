package com.localdirectory.backend.business;

import com.localdirectory.backend.common.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/businesses")
public class NearbyBusinessController {

    private final NearbyBusinessService nearbyBusinessService;

    public NearbyBusinessController(NearbyBusinessService nearbyBusinessService) {
        this.nearbyBusinessService = nearbyBusinessService;
    }

    @GetMapping("/nearby")
    public PageResponse<NearbyBusiness> nearby(@RequestParam double lat,
                                               @RequestParam double lng,
                                               @RequestParam(defaultValue = "5") double radiusKm,
                                               @RequestParam(required = false) String q,
                                               @RequestParam(required = false) String category,
                                               @RequestParam(required = false) Integer minPrice,
                                               @RequestParam(required = false) Integer maxPrice,
                                               @RequestParam(required = false) Double minRating,
                                               @RequestParam(defaultValue = "false") boolean studentDiscount,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        BusinessFilter filter = new BusinessFilter(q, category, minPrice, maxPrice, minRating, studentDiscount, null);
        return nearbyBusinessService.search(lat, lng, radiusKm, filter, page, size);
    }
}
