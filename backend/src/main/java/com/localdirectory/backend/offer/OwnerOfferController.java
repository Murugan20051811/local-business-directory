package com.localdirectory.backend.offer;

import com.localdirectory.backend.user.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/owner")
public class OwnerOfferController {

    private final OfferService offerService;

    public OwnerOfferController(OfferService offerService) {
        this.offerService = offerService;
    }

    @PostMapping("/businesses/{businessId}/offers")
    @ResponseStatus(HttpStatus.CREATED)
    public OfferResponse create(@AuthenticationPrincipal User owner,
                                @PathVariable String businessId,
                                @Valid @RequestBody OfferRequest request) {
        return offerService.create(owner, businessId, request);
    }

    @GetMapping("/businesses/{businessId}/offers")
    public List<OfferResponse> list(@AuthenticationPrincipal User owner, @PathVariable String businessId) {
        return offerService.listForOwner(owner, businessId);
    }

    @PutMapping("/offers/{offerId}")
    public OfferResponse update(@AuthenticationPrincipal User owner,
                                @PathVariable String offerId,
                                @Valid @RequestBody OfferRequest request) {
        return offerService.update(owner, offerId, request);
    }

    @PatchMapping("/offers/{offerId}/active")
    public OfferResponse setActive(@AuthenticationPrincipal User owner,
                                   @PathVariable String offerId,
                                   @Valid @RequestBody ActiveRequest request) {
        return offerService.setActive(owner, offerId, request.active());
    }

    @DeleteMapping("/offers/{offerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal User owner, @PathVariable String offerId) {
        offerService.delete(owner, offerId);
    }
}
