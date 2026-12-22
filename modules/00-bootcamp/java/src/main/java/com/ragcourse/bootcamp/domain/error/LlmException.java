package com.ragcourse.bootcamp.domain.error;

/** The LLM provider failed and retrying will not help (HTTP 502). */
public class LlmException extends RuntimeException {

    public LlmException(String message) {
        super(message);
    }

    public LlmException(String message, Throwable cause) {
        super(message, cause);
    }
}
