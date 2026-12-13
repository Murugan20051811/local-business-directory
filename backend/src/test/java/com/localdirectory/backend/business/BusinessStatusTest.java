package com.localdirectory.backend.business;

import org.junit.jupiter.api.Test;

import static com.localdirectory.backend.business.BusinessStatus.*;
import static org.assertj.core.api.Assertions.assertThat;

class BusinessStatusTest {

    @Test
    void pending_canBeApprovedOrRejected_only() {
        assertThat(PENDING.canMoveTo(APPROVED)).isTrue();
        assertThat(PENDING.canMoveTo(REJECTED)).isTrue();
        assertThat(PENDING.canMoveTo(SUSPENDED)).isFalse();
        assertThat(PENDING.canMoveTo(PENDING)).isFalse();
    }

    @Test
    void approved_canOnlyBeSuspended() {
        assertThat(APPROVED.canMoveTo(SUSPENDED)).isTrue();
        assertThat(APPROVED.canMoveTo(APPROVED)).isFalse();
        assertThat(APPROVED.canMoveTo(REJECTED)).isFalse();
        assertThat(APPROVED.canMoveTo(PENDING)).isFalse();
    }

    @Test
    void suspended_canOnlyBeApproved() {
        assertThat(SUSPENDED.canMoveTo(APPROVED)).isTrue();
        assertThat(SUSPENDED.canMoveTo(REJECTED)).isFalse();
        assertThat(SUSPENDED.canMoveTo(PENDING)).isFalse();
    }

    @Test
    void rejected_cannotMoveByAdmin() {
        for (BusinessStatus target : values()) {
            assertThat(REJECTED.canMoveTo(target)).isFalse();
        }
    }
}