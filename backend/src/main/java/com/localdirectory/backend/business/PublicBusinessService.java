package com.localdirectory.backend.business;

import com.localdirectory.backend.common.PageResponse;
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

@Service
public class PublicBusinessService {

    private static final int MAX_PAGE_SIZE = 50;

    private final MongoTemplate mongoTemplate;

    public PublicBusinessService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public PageResponse<BusinessSummary> search(int page, int size) {
        Pageable pageable = PageRequest.of(
                Math.max(0, page),
                Math.min(Math.max(1, size), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")));

        Criteria criteria = publicOnly();   // later steps add filters to this

        long total = mongoTemplate.count(new Query(criteria), Business.class);
        List<Business> found = mongoTemplate.find(new Query(criteria).with(pageable), Business.class);

        Instant now = Instant.now();
        List<BusinessSummary> content = found.stream().map(b -> BusinessSummary.from(b, now)).toList();
        return PageResponse.of(new PageImpl<>(content, pageable, total));
    }

    /** The one place that defines "public". Every public query starts from this. */
    static Criteria publicOnly() {
        return Criteria.where("status").is(BusinessStatus.APPROVED).and("active").is(true);
    }
}