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
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.data.mongodb.core.query.TextQuery;
import org.springframework.stereotype.Service;
import com.localdirectory.backend.exception.ResourceNotFoundException;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class PublicBusinessService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final int MAX_QUERY_LENGTH = 100;
    private static final int SUGGEST_LIMIT = 8;
    private static final Pattern SLUG = Pattern.compile("^[a-z0-9-]{1,60}$");

    private final MongoTemplate mongoTemplate;

    public PublicBusinessService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public BusinessDetail getPublic(String id) {
        Business business = mongoTemplate.findOne(
                new Query(publicOnly().and("id").is(id)), Business.class);
        if (business == null) {
            throw new ResourceNotFoundException("Business not found");
        }
        return BusinessDetail.from(business, Instant.now());
    }

    public PageResponse<BusinessSummary> search(BusinessFilter filter, int page, int size) {
        validate(filter);
        String text = normalizeText(filter.q());
        String sort = filter.sort() == null ? "newest" : filter.sort();
        boolean relevance = sort.equals("relevance");
        if (relevance && text == null) {
            throw new BadRequestException("sort=relevance needs a search term (q)");
        }

        Instant now = Instant.now();
        Criteria criteria = buildCriteria(filter, now);
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(safePage, safeSize, sortFor(sort));

        long total = mongoTemplate.count(buildQuery(text, criteria, false), Business.class);
        List<Business> found = mongoTemplate.find(
                buildQuery(text, criteria, relevance).with(pageable), Business.class);

        List<BusinessSummary> content = found.stream().map(b -> BusinessSummary.from(b, now)).toList();
        return PageResponse.of(new PageImpl<>(content, pageable, total));
    }

    /** Autocomplete: approved, active businesses whose lowercase name starts with the prefix. */
    public List<BusinessSuggestion> suggest(String prefix) {
        String p = clean(prefix);
        if (p == null || p.length() < 2) {
            return List.of();
        }
        if (p.length() > 50) {
            throw new BadRequestException("q must be at most 50 characters");
        }
        String lower = p.toLowerCase(Locale.ROOT);

        Criteria criteria = publicOnly().and("nameLower").regex("^" + Pattern.quote(lower));
        Query query = new Query(criteria)
                .with(Sort.by(Sort.Direction.ASC, "nameLower").and(Sort.by(Sort.Direction.ASC, "id")))
                .limit(SUGGEST_LIMIT);
        query.fields().include("name", "address");

        return mongoTemplate.find(query, Business.class).stream()
                .map(BusinessSuggestion::from)
                .toList();
    }

    private static Query buildQuery(String text, Criteria criteria, boolean sortByScore) {
        if (text == null) {
            return new Query(criteria);
        }
        TextQuery textQuery = TextQuery.queryText(TextCriteria.forDefaultLanguage().matchingAny(text.split(" ")));
        if (sortByScore) {
            textQuery.sortByScore();
        }
        textQuery.addCriteria(criteria);
        return textQuery;
    }

    private static Sort sortFor(String sort) {
        Sort byId = Sort.by(Sort.Direction.DESC, "id");
        return switch (sort) {
            case "newest" -> Sort.by(Sort.Direction.DESC, "createdAt").and(byId);
            case "rating" -> Sort.by(Sort.Direction.DESC, "averageRating").and(byId);
            case "relevance" -> byId;   // the score sort is added by sortByScore()
            default -> throw new BadRequestException("sort must be newest, rating or relevance");
        };
    }

    /** Keeps letters, digits and spaces only, so $text operators (quotes, minus) can't be used. */
    static String normalizeText(String q) {
        if (q == null) {
            return null;
        }
        String cleaned = q.replaceAll("[^\\p{L}\\p{M}\\p{N} ]", " ").trim().replaceAll("\\s+", " ");
        return cleaned.isEmpty() ? null : cleaned;
    }

    private static String clean(String value) {
        return value == null ? null : value.trim().replaceAll("\\s+", " ");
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
        if (f.q() != null && f.q().length() > MAX_QUERY_LENGTH) {
            throw new BadRequestException("q must be at most 100 characters");
        }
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