package com.localdirectory.backend.business;

import com.localdirectory.backend.category.Category;
import com.localdirectory.backend.category.CategoryRepository;
import com.localdirectory.backend.common.PageResponse;
import com.localdirectory.backend.exception.BadRequestException;
import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.ResourceNotFoundException;
import com.localdirectory.backend.user.User;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@Service
public class BusinessService {

    static final int MAX_LISTINGS_PER_OWNER = 10;
    private static final int MAX_PAGE_SIZE = 50;

    private final BusinessRepository businessRepository;
    private final CategoryRepository categoryRepository;

            /** Trims and collapses runs of whitespace: "  Campus   Bites " becomes "Campus Bites". */
    private static String clean(String value) {
        return value == null ? null : value.trim().replaceAll("\\s+", " ");
    }

    public BusinessService(BusinessRepository businessRepository, CategoryRepository categoryRepository) {
        this.businessRepository = businessRepository;
        this.categoryRepository = categoryRepository;
    }

    public OwnerBusinessResponse setActive(User owner, String id, boolean active) {
        Business business = findOwned(owner, id);
        business.setActive(active);
        return OwnerBusinessResponse.from(businessRepository.save(business));
    }

        /** About 22 metres. Smaller pin movements are not treated as "moving the business". */
    private static final double MOVE_THRESHOLD_DEGREES = 0.0002;

    public OwnerBusinessResponse update(User owner, String id, BusinessRequest request) {
        Business business = findOwned(owner, id);

        if (business.getStatus() == BusinessStatus.SUSPENDED) {
            throw new ConflictException("This listing is suspended and cannot be edited");
        }

        // Must run BEFORE applyRequest, which overwrites the old values.
        boolean criticalChange = changesCriticalFields(business, request);

        applyRequest(business, request);

        if (business.getStatus() == BusinessStatus.REJECTED) {
            business.setStatus(BusinessStatus.PENDING);   // resubmitted for review
            business.setRejectionReason(null);
        } else if (business.getStatus() == BusinessStatus.APPROVED && criticalChange) {
            business.setStatus(BusinessStatus.PENDING);   // needs a fresh look
        }

        return OwnerBusinessResponse.from(businessRepository.save(business));
    }

    static boolean changesCriticalFields(Business current, BusinessRequest request) {
        if (!same(current.getName(), request.name())) {
            return true;
        }
        if (!Objects.equals(current.getCategorySlug(), request.categorySlug())) {
            return true;
        }
        Address address = current.getAddress();
        BusinessRequest.AddressRequest newAddress = request.address();
        if (address == null
                || !same(address.street(), newAddress.street())
                || !same(address.city(), newAddress.city())
                || !same(address.postalCode(), newAddress.postalCode())) {
            return true;
        }
        // GeoJsonPoint: x = longitude, y = latitude
        double latDiff = Math.abs(current.getLocation().getY() - request.latitude());
        double lngDiff = Math.abs(current.getLocation().getX() - request.longitude());
        return latDiff > MOVE_THRESHOLD_DEGREES || lngDiff > MOVE_THRESHOLD_DEGREES;
    }

    private static boolean same(String a, String b) {
        return normalize(a).equals(normalize(b));
    }

    private static String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    public OwnerBusinessResponse create(User owner, BusinessRequest request) {
        if (businessRepository.countByOwnerId(owner.getId()) >= MAX_LISTINGS_PER_OWNER) {
            throw new ConflictException("You can have at most " + MAX_LISTINGS_PER_OWNER + " listings");
        }

        Business business = new Business();
        business.setOwnerId(owner.getId());   // from the token, never from the request
        applyRequest(business, request);      // status stays PENDING (the field default)

        return OwnerBusinessResponse.from(businessRepository.save(business));
    }

    public PageResponse<OwnerBusinessResponse> listMine(User owner, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), MAX_PAGE_SIZE);
        var pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));

        return PageResponse.of(businessRepository.findByOwnerId(owner.getId(), pageable)
                .map(OwnerBusinessResponse::from));
    }

    public OwnerBusinessResponse getMine(User owner, String id) {
        return OwnerBusinessResponse.from(findOwned(owner, id));
    }

    /** Someone else's business looks exactly like a missing one: 404, never 403. */
    Business findOwned(User owner, String id) {
        return businessRepository.findById(id)
                .filter(b -> owner.getId().equals(b.getOwnerId()))
                .orElseThrow(() -> new ResourceNotFoundException("Business not found: " + id));
    }

    /** Copies request data onto the document. Reused by the edit endpoint in 5.3. */
    void applyRequest(Business business, BusinessRequest request) {
        Category category = categoryRepository.findBySlug(request.categorySlug())
                .filter(Category::isActive)
                .orElseThrow(() -> new BadRequestException("Unknown category: " + request.categorySlug()));

                business.setName(clean(request.name()));
        business.setDescription(request.description());
        business.setCategorySlug(category.getSlug());
        business.setTags(normalizeTags(request.tags()));
        business.setAddress(new Address(
                clean(request.address().street()),
                clean(request.address().city()),
                request.address().state(),
                clean(request.address().postalCode())));
        business.setCoordinates(request.latitude(), request.longitude());
        business.setPhone(request.phone());
        business.setEmail(request.email());
        business.setWebsite(request.website());
        business.setPriceRange(request.priceRange());
        business.setHours(toHours(request.hours()));
    }

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(tags.stream()
                .filter(Objects::nonNull)
                .map(tag -> tag.trim().toLowerCase(Locale.ROOT))
                .filter(tag -> !tag.isEmpty())
                .distinct()
                .toList());
    }

    private List<DayHours> toHours(List<BusinessRequest.HoursRequest> hours) {
        List<DayHours> result = new ArrayList<>();
        if (hours == null) {
            return result;
        }
        Set<DayOfWeek> seen = new HashSet<>();
        for (BusinessRequest.HoursRequest h : hours) {
            if (!seen.add(h.day())) {
                throw new BadRequestException("Duplicate day in hours: " + h.day());
            }
            if (h.closed()) {
                result.add(new DayHours(h.day(), null, null, true));
                continue;
            }
            if (h.open() == null || h.close() == null) {
                throw new BadRequestException("Opening and closing time are required for " + h.day());
            }
            // "HH:mm" strings sort correctly as text
            if (h.open().compareTo(h.close()) >= 0) {
                throw new BadRequestException("Opening time must be before closing time for " + h.day());
            }
            result.add(new DayHours(h.day(), h.open(), h.close(), false));
        }
        return result;
    }
}