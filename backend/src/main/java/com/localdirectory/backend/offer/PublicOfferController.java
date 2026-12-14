package com.localdirectory.backend.offer;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/businesses")
public class PublicOfferController {

    private final OfferService offerService;

    public PublicOfferController(OfferService offerService) {
        this.offerService = offerService;
    }

    @GetMapping("/{businessId}/offers")
    public List<PublicOfferResponse> list(@PathVariable String businessId) {
        return offerService.listPublic(businessId);
    }
}