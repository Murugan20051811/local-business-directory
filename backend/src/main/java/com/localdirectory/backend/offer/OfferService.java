package com.localdirectory.backend.offer;

import com.localdirectory.backend.business.Business;
import com.localdirectory.backend.business.BusinessRepository;
import com.localdirectory.backend.business.BusinessStatus;
import com.localdirectory.backend.exception.BadRequestException;
import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import com.localdirectory.backend.user.User;
import org.springframework.stereotype.Service;

import java.util.Comparator;

import java.time.Instant;

import java.util.List;

@Service
public class OfferService {

    static final int MAX_OFFERS_PER_BUSINESS = 20;

    private final OfferRepository offerRepository;
    private final BusinessRepository businessRepository;
    private final StudentDiscountService studentDiscountService;

    public OfferService(OfferRepository offerRepository, BusinessRepository businessRepository,
                        StudentDiscountService studentDiscountService) {
        this.offerRepository = offerRepository;
        this.businessRepository = businessRepository;
        this.studentDiscountService = studentDiscountService;
    }

    public List<PublicOfferResponse> listPublic(String businessId) {
        businessRepository.findById(businessId)
                .filter(b -> b.getStatus() == BusinessStatus.APPROVED && b.isActive())
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));

        Instant now = Instant.now();
        return offerRepository.findByBusinessIdAndActiveTrue(businessId).stream()
                .map(o -> PublicOfferResponse.from(o, now))
                .sorted(Comparator.comparingInt((PublicOfferResponse p) -> rank(p.state()))
                        .thenComparing(PublicOfferResponse::endDate))
                .toList();
    }

    static int rank(OfferState state) {
        return switch (state) {
            case LIVE -> 0;
            case UPCOMING -> 1;
            default -> 2;
        };
    }

    public OfferResponse create(User owner, String businessId, OfferRequest request) {
        Business business = findOwnedBusiness(owner, businessId);
        Instant now = Instant.now();
        validateDates(request, now, true);

        if (offerRepository.countByBusinessId(business.getId()) >= MAX_OFFERS_PER_BUSINESS) {
            throw new ConflictException("A business can have at most " + MAX_OFFERS_PER_BUSINESS + " offers");
        }

        Offer offer = new Offer();
        offer.setBusinessId(business.getId());
        apply(offer, request);
        Offer saved = offerRepository.save(offer);
        studentDiscountService.recompute(business.getId());
        return OfferResponse.from(saved, now);
    }

    public List<OfferResponse> listForOwner(User owner, String businessId) {
        findOwnedBusiness(owner, businessId);
        Instant now = Instant.now();
        return offerRepository.findByBusinessIdOrderByEndDateDesc(businessId).stream()
                .map(o -> OfferResponse.from(o, now))
                .toList();
    }

    public OfferResponse update(User owner, String offerId, OfferRequest request) {
        Offer offer = findOwnedOffer(owner, offerId);
        validateDates(request, Instant.now(), false);
        apply(offer, request);
        Offer saved = offerRepository.save(offer);
        studentDiscountService.recompute(saved.getBusinessId());
        return OfferResponse.from(saved, Instant.now());
    }

    public OfferResponse setActive(User owner, String offerId, boolean active) {
        Offer offer = findOwnedOffer(owner, offerId);
        offer.setActive(active);
        Offer saved = offerRepository.save(offer);
        studentDiscountService.recompute(saved.getBusinessId());
        return OfferResponse.from(saved, Instant.now());
    }

    public void delete(User owner, String offerId) {
        Offer offer = findOwnedOffer(owner, offerId);
        offerRepository.delete(offer);
        studentDiscountService.recompute(offer.getBusinessId());
    }

    /** An offer on someone else's business looks like it does not exist. */
    Offer findOwnedOffer(User owner, String offerId) {
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found"));
        boolean owns = businessRepository.findById(offer.getBusinessId())
                .map(b -> owner.getId().equals(b.getOwnerId()))
                .orElse(false);
        if (!owns) {
            throw new ResourceNotFoundException("Offer not found");
        }
        return offer;
    }

    /** Someone else's business looks like it does not exist. */
    Business findOwnedBusiness(User owner, String businessId) {
        return businessRepository.findById(businessId)
                .filter(b -> owner.getId().equals(b.getOwnerId()))
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
    }

    static void validateDates(OfferRequest r, Instant now, boolean mustEndInFuture) {
        if (!r.endDate().isAfter(r.startDate())) {
            throw new BadRequestException("endDate must be after startDate");
        }
        if (mustEndInFuture && !r.endDate().isAfter(now)) {
            throw new BadRequestException("endDate must be in the future");
        }
    }

    static void apply(Offer offer, OfferRequest r) {
        offer.setTitle(r.title().trim());
        String description = r.description() == null ? null : r.description().trim();
        offer.setDescription(description == null || description.isEmpty() ? null : description);
        offer.setStudentOnly(r.studentOnly());
        offer.setStartDate(r.startDate());
        offer.setEndDate(r.endDate());
    }
}
