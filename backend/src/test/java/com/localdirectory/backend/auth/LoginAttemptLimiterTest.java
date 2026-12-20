package com.localdirectory.backend.auth;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

class LoginAttemptLimiterTest {

    @Test
    void blocksAtFiveFailuresAndAllowsAttemptsAfterTheRollingWindow() {
        MutableClock clock = new MutableClock(Instant.parse("2026-12-20T00:00:00Z"));
        LoginAttemptLimiter limiter = new LoginAttemptLimiter(clock);

        for (int attempt = 0; attempt < LoginAttemptLimiter.MAX_FAILURES; attempt++) {
            limiter.recordFailure("asha@example.com");
        }
        assertThat(limiter.isBlocked("asha@example.com")).isTrue();

        clock.advance(LoginAttemptLimiter.WINDOW);

        assertThat(limiter.isBlocked("asha@example.com")).isFalse();
    }

    @Test
    void clearsFailuresAfterSuccessfulLogin() {
        LoginAttemptLimiter limiter = new LoginAttemptLimiter(Clock.systemUTC());
        for (int attempt = 0; attempt < LoginAttemptLimiter.MAX_FAILURES; attempt++) {
            limiter.recordFailure("asha@example.com");
        }

        limiter.clearFailures("asha@example.com");

        assertThat(limiter.isBlocked("asha@example.com")).isFalse();
    }

    private static final class MutableClock extends Clock {
        private Instant now;

        private MutableClock(Instant now) {
            this.now = now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("UTC");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }

        private void advance(Duration duration) {
            now = now.plus(duration);
        }
    }
}
