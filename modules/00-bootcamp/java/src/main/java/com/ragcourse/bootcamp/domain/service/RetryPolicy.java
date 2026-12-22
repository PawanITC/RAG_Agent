package com.ragcourse.bootcamp.domain.service;

import java.time.Duration;
import java.util.Objects;
import java.util.random.RandomGenerator;

/**
 * Exponential backoff with full jitter.
 *
 * <p>The delay before retry {@code n} (1-based) is drawn uniformly from
 * {@code [0, min(maxDelay, baseDelay * 2^(n-1))]}. Randomising the whole delay
 * ("full jitter") stops many clients from retrying in lock-step after an outage.
 */
public record RetryPolicy(int maxAttempts, Duration baseDelay, Duration maxDelay) {

    public RetryPolicy {
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("maxAttempts must be at least 1");
        }
        Objects.requireNonNull(baseDelay, "baseDelay");
        Objects.requireNonNull(maxDelay, "maxDelay");
    }

    public static RetryPolicy defaults() {
        return new RetryPolicy(3, Duration.ofMillis(50), Duration.ofSeconds(2));
    }

    public Duration backoff(int attempt, RandomGenerator random) {
        double exponential = baseDelay.toNanos() * Math.pow(2, attempt - 1);
        long cap = (long) Math.min(maxDelay.toNanos(), exponential);
        return cap <= 0 ? Duration.ZERO : Duration.ofNanos(random.nextLong(cap + 1));
    }
}
