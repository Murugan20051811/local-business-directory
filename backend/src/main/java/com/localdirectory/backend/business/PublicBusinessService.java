package com.localdirectory.backend.business;

import com.localdirectory.backend.common.PageResponse;
import com.localdirectory.backend.exception.BadRequestException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class PublicBusinessService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final Pattern SLUG = Pattern.compile("^[a-z0-9-]{1,60}$");

    private final MongoTemplate mongoTemplate;

    public PublicBusinessService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public PageResponse<BusinessSummary> search(BusinessFilter filter, int page, int size) {
        Pageable pageable = PageRequest.of(
                Math.max(0, page),
                Math.min(Math.max(1, size), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")));

        Instant now = Instant.now();
        Criteria criteria = buildCriteria(filter, now);

        long total = mongoTemplate.count(new Query(criteria), Business.class);
        List<Business> found = mongoTemplate.find(new Query(criteria).with(pageable), Business.class);

        List<BusinessSummary> content = found.stream().map(b -> BusinessSummary.from(b, now)).toList();
        return PageResponse.of(new PageImpl<>(content, pageable, total));
    }

    static Criteria buildCriteria(BusinessFilter f, Instant now) {
        validate(f);
        Criteria criteria = publicOnly();

        if (f.category() != null) {
            criteria = criteria.and("categorySlug").is(f.category());
        }
        if (f.minPrice() != null || f.maxPrice() != null) {
            Criteria price = criteria.and("priceRange");
            if (f.minPrice() != null) {
                price = price.gte(f.minPrice());
            }
            if (f.maxPrice() != null) {
                price = price.lte(f.maxPrice());
            }
        }
        if (f.minRating() != null) {
            criteria = criteria.and("averageRating").gte(f.minRating());
        }
        if (f.studentDiscount()) {
            criteria = criteria.and("studentDiscountValidUntil").gt(now);
        }
        return criteria;
    }

    static void validate(BusinessFilter f) {
        if (f.category() != null && !SLUG.matcher(f.category()).matches()) {
            throw new BadRequestException("Invalid category");
        }
        if (f.minPrice() != null && (f.minPrice() < 1 || f.minPrice() > 3)) {
            throw new BadRequestException("minPrice must be 1 to 3");
        }
        if (f.maxPrice() != null && (f.maxPrice() < 1 || f.maxPrice() > 3)) {
            throw new BadRequestException("maxPrice must be 1 to 3");
        }
        if (f.minPrice() != null && f.maxPrice() != null && f.minPrice() > f.maxPrice()) {
            throw new BadRequestException("minPrice cannot be greater than maxPrice");
        }
        if (f.minRating() != null && (f.minRating() < 0 || f.minRating() > 5)) {
            throw new BadRequestException("minRating must be 0 to 5");
        }
    }

    /** The one place that defines "public". Every public query starts from this. */
    static Criteria publicOnly() {
        return Criteria.where("status").is(BusinessStatus.APPROVED).and("active").is(true);
    }
}