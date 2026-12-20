package com.localdirectory.backend.auth;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Component
public class LoginAttemptLimiter {

    static final int MAX_FAILURES = 5;
    static final Duration WINDOW = Duration.ofMinutes(15);

    private final Clock clock;
    private final Map<String, ArrayDeque<Instant>> failures = new HashMap<>();
    private int requestsSinceCleanup;

    public LoginAttemptLimiter() {
        this(Clock.systemUTC());
    }

    LoginAttemptLimiter(Clock clock) {
        this.clock = clock;
    }

    public synchronized boolean isBlocked(String email) {
        cleanupExpiredFailures(email);
        ArrayDeque<Instant> attempts = failures.get(email);
        return attempts != null && attempts.size() >= MAX_FAILURES;
    }

    public synchronized void recordFailure(String email) {
        cleanupExpiredFailures(email);
        failures.computeIfAbsent(email, ignored -> new ArrayDeque<>()).addLast(clock.instant());
    }

    public synchronized void clearFailures(String email) {
        failures.remove(email);
    }

    private void cleanupExpiredFailures(String email) {
        removeExpiredFailures(email);
        if (++requestsSinceCleanup >= 256) {
            removeExpiredFailures();
            requestsSinceCleanup = 0;
        }
    }

    private void removeExpiredFailures(String email) {
        ArrayDeque<Instant> attempts = failures.get(email);
        if (attempts == null) {
            return;
        }
        Instant cutoff = clock.instant().minus(WINDOW);
        while (!attempts.isEmpty() && !attempts.peekFirst().isAfter(cutoff)) {
            attempts.removeFirst();
        }
        if (attempts.isEmpty()) {
            failures.remove(email);
        }
    }

    private void removeExpiredFailures() {
        Instant cutoff = clock.instant().minus(WINDOW);
        Iterator<Map.Entry<String, ArrayDeque<Instant>>> entries = failures.entrySet().iterator();
        while (entries.hasNext()) {
            ArrayDeque<Instant> attempts = entries.next().getValue();
            while (!attempts.isEmpty() && !attempts.peekFirst().isAfter(cutoff)) {
                attempts.removeFirst();
            }
            if (attempts.isEmpty()) {
                entries.remove();
            }
        }
    }
}
