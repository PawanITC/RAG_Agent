package com.ragcourse.bootcamp.domain.error;

/** A transient failure persisted after every allowed attempt (HTTP 503). */
public class RetryExhaustedException extends LlmException {

    private final int attempts;

    public RetryExhaustedException(int attempts, Throwable cause) {
        super("gave up after %d attempts: %s".formatted(attempts, cause.getMessage()), cause);
        this.attempts = attempts;
    }

    public int attempts() {
        return attempts;
    }
}
