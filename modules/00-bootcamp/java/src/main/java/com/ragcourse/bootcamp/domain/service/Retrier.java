package com.ragcourse.bootcamp.domain.service;

import com.ragcourse.bootcamp.domain.error.LlmException;
import com.ragcourse.bootcamp.domain.error.RetryExhaustedException;
import com.ragcourse.bootcamp.domain.error.TransientLlmException;
import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;

/** Runs an operation, retrying on {@link TransientLlmException} according to a {@link RetryPolicy}. */
public final class Retrier {

    /** Abstraction over {@code Thread.sleep} so tests run instantly. */
    @FunctionalInterface
    public interface Sleeper {
        void sleep(Duration duration) throws InterruptedException;
    }

    /** The result of an operation plus the number of attempts it took. */
    public record Attempted<T>(T value, int attempts) {
    }

    private final RetryPolicy policy;
    private final Sleeper sleeper;
    private final Supplier<RandomGenerator> random;

    public Retrier(RetryPolicy policy) {
        this(policy, Thread::sleep, ThreadLocalRandom::current);
    }

    public Retrier(RetryPolicy policy, Sleeper sleeper, Supplier<RandomGenerator> random) {
        this.policy = policy;
        this.sleeper = sleeper;
        this.random = random;
    }

    public <T> Attempted<T> execute(Supplier<T> operation) {
        int attempt = 1;
        while (true) {
            try {
                return new Attempted<>(operation.get(), attempt);
            } catch (TransientLlmException e) {
                if (attempt >= policy.maxAttempts()) {
                    throw new RetryExhaustedException(attempt, e);
                }
                pause(policy.backoff(attempt, random.get()));
                attempt++;
            }
        }
    }

    private void pause(Duration delay) {
        try {
            sleeper.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new LlmException("interrupted while waiting to retry", e);
        }
    }
}
