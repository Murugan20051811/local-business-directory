package com.localdirectory.backend.business;

import com.localdirectory.backend.exception.BadRequestException;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.query.Criteria;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NearbyBusinessServiceTest {

    @Test
    void validateLocation_acceptsNormalValues() {
        assertThatCode(() -> NearbyBusinessService.validateLocation(13.0102, 80.2354, 5))
                .doesNotThrowAnyException();
    }

    @Test
    void validateLocation_rejectsOutOfRangeCoordinates() {
        assertThatThrownBy(() -> NearbyBusinessService.validateLocation(91.0, 13.0102, 5))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> NearbyBusinessService.validateLocation(-91.0, 13.0102, 5))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> NearbyBusinessService.validateLocation(13.0, 181, 5))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> NearbyBusinessService.validateLocation(Double.NaN, 80, 5))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void validateLocation_limitsTheRadius() {
        assertThatThrownBy(() -> NearbyBusinessService.validateLocation(13, 80, 0.05))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> NearbyBusinessService.validateLocation(13, 80, 51))
                .isInstanceOf(BadRequestException.class);
        assertThatCode(() -> NearbyBusinessService.validateLocation(13, 80, 50))
                .doesNotThrowAnyException();
    }

    @Test
    void geoNearStage_usesLongitudeFirst_metres_andThePublicRule() {
        Criteria criteria = PublicBusinessService.buildCriteria(
                new BusinessFilter(null, null, null, null, null, false, null), Instant.now());

        Document stage = NearbyBusinessService.geoNearStage(13.0102, 80.2354, 5, criteria);
        Document body = (Document) stage.get("$geoNear");
        Document near = (Document) body.get("near");

        assertThat(near.get("coordinates")).isEqualTo(List.of(80.2354, 13.0102));
        assertThat(body.get("maxDistance")).isEqualTo(5000.0);
        assertThat(body.get("spherical")).isEqualTo(true);
        assertThat(((Document) body.get("query")).get("status")).isEqualTo(BusinessStatus.APPROVED);
    }

    @Test
    void addKeyword_escapesTheRegexAndSearchesNameAndTags() {
        Criteria criteria = Criteria.where("status").is(BusinessStatus.APPROVED);

        NearbyBusinessService.addKeyword(criteria, "  .* ");   // sanitised to blank, so nothing is added
        assertThat(criteria.getCriteriaObject().containsKey("$or")).isFalse();

        NearbyBusinessService.addKeyword(criteria, "Pizza!");   // punctuation is stripped by normalizeText
        Document doc = criteria.getCriteriaObject();
        assertThat(doc.containsKey("$or")).isTrue();
        assertThat(doc.get("$or").toString()).contains("nameLower").contains("tags").contains("pizza");
    }

    @Test
    void addKeyword_blankAddsNothing() {
        Criteria criteria = Criteria.where("status").is(BusinessStatus.APPROVED);

        NearbyBusinessService.addKeyword(criteria, null);
        NearbyBusinessService.addKeyword(criteria, "   ");

        assertThat(criteria.getCriteriaObject().containsKey("$or")).isFalse();
    }
}