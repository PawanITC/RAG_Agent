package com.ragcourse.bootcamp.domain.error;

/** The LLM provider failed temporarily (timeout, rate limit, 5xx); retrying may help (HTTP 503). */
public class TransientLlmException extends LlmException {

    public TransientLlmException(String message) {
        super(message);
    }

    public TransientLlmException(String message, Throwable cause) {
        super(message, cause);
    }
}
