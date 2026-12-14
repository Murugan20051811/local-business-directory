package com.localdirectory.backend.review;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RatingServiceTest {

    @Test
    void roundsToOneDecimal() {
        assertThat(RatingService.roundOneDecimal(3.4666)).isEqualTo(3.5);
        assertThat(RatingService.roundOneDecimal(4.0)).isEqualTo(4.0);
        assertThat(RatingService.roundOneDecimal(2.04)).isEqualTo(2.0);
    }
}
