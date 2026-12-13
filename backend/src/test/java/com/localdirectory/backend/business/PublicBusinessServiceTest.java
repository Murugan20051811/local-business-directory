package com.localdirectory.backend.business;

import com.localdirectory.backend.exception.BadRequestException;
import com.localdirectory.backend.exception.ResourceNotFoundException;

import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;


import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PublicBusinessServiceTest {

    @Mock
    private MongoTemplate mongoTemplate;

    private PublicBusinessService service;

    @BeforeEach
    void setUp() {
        service = new PublicBusinessService(mongoTemplate);
    }

    private static BusinessFilter filter(String q, String category, Integer minPrice, Integer maxPrice,
                                         Double minRating, boolean discount, String sort) {
        return new BusinessFilter(q, category, minPrice, maxPrice, minRating, discount, sort);
    }

    private static BusinessFilter empty() {
        return filter(null, null, null, null, null, false, null);
    }

    // ---------- normalizeText ----------

    @Test
    void normalizeText_stripsOperatorsAndCollapsesSpaces() {
        assertThat(PublicBusinessService.normalizeText("  \"campus\"   -bites  ")).isEqualTo("campus bites");
    }

    @Test
    void getPublic_returns404WhenNothingMatches() {
        when(mongoTemplate.findOne(any(Query.class), eq(Business.class))).thenReturn(null);

        assertThatThrownBy(() -> service.getPublic("nope"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getPublic_queryContainsThePublicRuleAndTheId() {
        Business b = new Business();
        b.setId("b1");
        b.setName("Campus Bites");
        b.setCoordinates(13.0102, 80.2354);
        when(mongoTemplate.findOne(any(Query.class), eq(Business.class))).thenReturn(b);

        BusinessDetail detail = service.getPublic("b1");

        ArgumentCaptor<Query> captor = ArgumentCaptor.forClass(Query.class);
        verify(mongoTemplate).findOne(captor.capture(), eq(Business.class));
        Document q = captor.getValue().getQueryObject();
        assertThat(q.get("status")).isEqualTo(BusinessStatus.APPROVED);
        assertThat(q.get("active")).isEqualTo(true);
        assertThat(detail.latitude()).isEqualTo(13.0102);
        assertThat(detail.longitude()).isEqualTo(80.2354);
    }

    @Test
    void normalizeText_blankBecomesNull() {
        assertThat(PublicBusinessService.normalizeText("   ")).isNull();
        assertThat(PublicBusinessService.normalizeText("\"-\"")).isNull();
        assertThat(PublicBusinessService.normalizeText(null)).isNull();
    }

    @Test
    void normalizeText_keepsAccentsAndTamilVowelSigns() {
        assertThat(PublicBusinessService.normalizeText("café")).isEqualTo("café");
        // க + ா + ப + ி : the vowel signs are combining marks, not base letters
        String tamil = "\u0B95\u0BBE\u0BAA\u0BBF";
        assertThat(PublicBusinessService.normalizeText(tamil)).isEqualTo(tamil);
    }

    // ---------- validate ----------

    @Test
    void validate_acceptsAnEmptyFilter() {
        assertThatCode(() -> PublicBusinessService.validate(empty())).doesNotThrowAnyException();
    }

    @Test
    void validate_rejectsBadValues() {
        assertThatThrownBy(() -> PublicBusinessService.validate(
                filter("a".repeat(101), null, null, null, null, false, null)))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> PublicBusinessService.validate(
                filter(null, "BAD SLUG!", null, null, null, false, null)))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> PublicBusinessService.validate(
                filter(null, null, 0, null, null, false, null)))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> PublicBusinessService.validate(
                filter(null, null, null, 4, null, false, null)))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> PublicBusinessService.validate(
                filter(null, null, 3, 1, null, false, null)))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> PublicBusinessService.validate(
                filter(null, null, null, null, 5.5, false, null)))
                .isInstanceOf(BadRequestException.class);
    }

    // ---------- buildCriteria ----------

    @Test
    void buildCriteria_alwaysStartsWithThePublicRule() {
        Document doc = PublicBusinessService.buildCriteria(empty(), Instant.now()).getCriteriaObject();

        assertThat(doc.get("status")).isEqualTo(BusinessStatus.APPROVED);
        assertThat(doc.get("active")).isEqualTo(true);
        assertThat(doc.containsKey("categorySlug")).isFalse();
    }

    @Test
    void buildCriteria_priceUsesBothBounds() {
        Document doc = PublicBusinessService.buildCriteria(
                filter(null, "cafes", 2, 3, null, false, null), Instant.now()).getCriteriaObject();

        assertThat(doc.get("categorySlug")).isEqualTo("cafes");
        assertThat(doc.get("priceRange")).isEqualTo(new Document("$gte", 2).append("$lte", 3));
        assertThat(doc.get("status")).isEqualTo(BusinessStatus.APPROVED);
    }

    @Test
    void buildCriteria_addsRatingAndDiscountConditions() {
        Instant now = Instant.parse("2026-12-13T00:00:00Z");

        Document doc = PublicBusinessService.buildCriteria(
                filter(null, null, null, null, 4.0, true, null), now).getCriteriaObject();

        assertThat(doc.get("averageRating")).isEqualTo(new Document("$gte", 4.0));
        assertThat(doc.get("studentDiscountValidUntil")).isEqualTo(new Document("$gt", now));
    }

    @Test
    void buildCriteria_discountFalseMeansNoFilter() {
        Document doc = PublicBusinessService.buildCriteria(empty(), Instant.now()).getCriteriaObject();

        assertThat(doc.containsKey("studentDiscountValidUntil")).isFalse();
    }

    // ---------- search ----------

    @Test
    void search_relevanceWithoutKeyword_isRejected() {
        assertThatThrownBy(() -> service.search(
                filter(null, null, null, null, null, false, "relevance"), 0, 20))
                .isInstanceOf(BadRequestException.class);

        verifyNoInteractions(mongoTemplate);
    }

    @Test
    void search_unknownSort_isRejected() {
        assertThatThrownBy(() -> service.search(
                filter(null, null, null, null, null, false, "bogus"), 0, 20))
                .isInstanceOf(BadRequestException.class);

        verifyNoInteractions(mongoTemplate);
    }

    @Test
    void search_capsThePageSize() {
        when(mongoTemplate.count(any(Query.class), eq(Business.class))).thenReturn(0L);
        when(mongoTemplate.find(any(Query.class), eq(Business.class))).thenReturn(List.of());

        service.search(empty(), -5, 1000);

        ArgumentCaptor<Query> captor = ArgumentCaptor.forClass(Query.class);
        verify(mongoTemplate).find(captor.capture(), eq(Business.class));
        assertThat(captor.getValue().getLimit()).isEqualTo(50);
        assertThat(captor.getValue().getSkip()).isZero();
    }

    // ---------- suggest ----------

    @Test
    void suggest_tooShortReturnsEmptyWithoutTouchingTheDatabase() {
        assertThat(service.suggest(null)).isEmpty();
        assertThat(service.suggest(" c ")).isEmpty();

        verifyNoInteractions(mongoTemplate);
    }

    @Test
    void suggest_tooLongIsRejected() {
        assertThatThrownBy(() -> service.suggest("a".repeat(51)))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void suggest_escapesTheRegexAndLimitsResults() {
        when(mongoTemplate.find(any(Query.class), eq(Business.class))).thenReturn(List.of());

        service.suggest(".*");

        ArgumentCaptor<Query> captor = ArgumentCaptor.forClass(Query.class);
        verify(mongoTemplate).find(captor.capture(), eq(Business.class));
        Document queryDoc = captor.getValue().getQueryObject();

        assertThat(String.valueOf(queryDoc.get("nameLower"))).startsWith("^").contains("\\Q.*\\E");
        assertThat(queryDoc.get("status")).isEqualTo(BusinessStatus.APPROVED);
        assertThat(captor.getValue().getLimit()).isEqualTo(8);
    }
}