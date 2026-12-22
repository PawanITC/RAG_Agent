package com.ragcourse.bootcamp.domain.error;

/** The input is well-formed but violates a business rule (HTTP 422). */
public class DomainValidationException extends RuntimeException {

    public DomainValidationException(String message) {
        super(message);
    }
}
