package com.ragcourse.bootcamp.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ragcourse.bootcamp.domain.error.LlmException;
import com.ragcourse.bootcamp.domain.error.RetryExhaustedException;
import com.ragcourse.bootcamp.domain.error.TransientLlmException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class RetrierTest {

    private final List<Duration> sleeps = new ArrayList<>();
    private final Retrier retrier = new Retrier(RetryPolicy.defaults(), sleeps::add, () -> new SplittableRandom(0));

    private static Supplier<String> failingThenOk(int failures, RuntimeException error, AtomicInteger calls) {
        return () -> {
            if (calls.incrementAndGet() <= failures) {
                throw error;
            }
            return "ok";
        };
    }

    @Test
    void successOnFirstAttemptDoesNotSleep() {
        AtomicInteger calls = new AtomicInteger();
        assertThat(retrier.execute(failingThenOk(0, new TransientLlmException("x"), calls)))
                .isEqualTo(new Retrier.Attempted<>("ok", 1));
        assertThat(sleeps).isEmpty();
    }

    @Test
    void transientFailureIsRetriedUntilSuccess() {
        AtomicInteger calls = new AtomicInteger();
        assertThat(retrier.execute(failingThenOk(2, new TransientLlmException("x"), calls)).attempts()).isEqualTo(3);
        assertThat(calls).hasValue(3);
        assertThat(sleeps).hasSize(2);
    }

    @Test
    void givesUpAfterMaxAttempts() {
        AtomicInteger calls = new AtomicInteger();
        assertThatThrownBy(() -> retrier.execute(failingThenOk(99, new TransientLlmException("down"), calls)))
                .isInstanceOfSatisfying(RetryExhaustedException.class, e -> {
                    assertThat(e.attempts()).isEqualTo(3);
                    assertThat(e).hasMessageContaining("down");
                });
        assertThat(calls).hasValue(3);
    }

    @Test
    void nonTransientErrorsAreNotRetried() {
        AtomicInteger calls = new AtomicInteger();
        assertThatThrownBy(() -> retrier.execute(failingThenOk(99, new LlmException("bad request"), calls)))
                .isExactlyInstanceOf(LlmException.class);
        assertThat(calls).hasValue(1);
    }

    @Test
    void backoffUsesFullJitterBelowAnExponentialCap() {
        RetryPolicy policy = new RetryPolicy(3, Duration.ofMillis(100), Duration.ofSeconds(1));
        SplittableRandom random = new SplittableRandom(0);
        long[][] attemptAndCapMillis = {{1, 100}, {2, 200}, {3, 400}, {4, 800}, {5, 1000}, {10, 1000}};
        for (long[] row : attemptAndCapMillis) {
            Duration cap = Duration.ofMillis(row[1]);
            Duration max = Duration.ZERO;
            for (int i = 0; i < 200; i++) {
                Duration d = policy.backoff((int) row[0], random);
                assertThat(d).isBetween(Duration.ZERO, cap);
                max = d.compareTo(max) > 0 ? d : max;
            }
            assertThat(max).isGreaterThan(cap.dividedBy(2));
        }
    }

    @Test
    void policyRequiresAtLeastOneAttempt() {
        assertThatThrownBy(() -> new RetryPolicy(0, Duration.ZERO, Duration.ZERO))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
