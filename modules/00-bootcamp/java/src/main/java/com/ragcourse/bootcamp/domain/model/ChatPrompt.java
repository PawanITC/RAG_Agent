package com.ragcourse.bootcamp.domain.model;

import java.util.Objects;

/** A user message plus an optional system instruction. */
public record ChatPrompt(String message, String system) {

    public ChatPrompt {
        Objects.requireNonNull(message, "message");
    }

    public static ChatPrompt of(String message) {
        return new ChatPrompt(message, null);
    }
}
