package com.ragcourse.bootcamp.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Typed, validated configuration bound from {@code bootcamp.*} (see application.yml).
 * The same {@code BOOTCAMP_*} environment variables configure the Python track.
 */
@Validated
@ConfigurationProperties(prefix = "bootcamp")
public record BootcampProperties(
        @DefaultValue @Valid Llm llm,
        @DefaultValue @Valid Batch batch,
        @DefaultValue @Valid Retry retry) {

    public enum Provider { FAKE, OPENAI }

    public record Llm(@DefaultValue("fake") Provider provider, @DefaultValue("llama3.2") @NotBlank String model) {
    }

    public record Batch(@DefaultValue("4") @Min(1) @Max(64) int maxConcurrency) {
    }

    public record Retry(
            @DefaultValue("3") @Min(1) @Max(10) int maxAttempts,
            @DefaultValue("0.05") @DecimalMin("0.0") double baseDelaySeconds,
            @DefaultValue("2.0") @DecimalMin("0.0") double maxDelaySeconds) {

        public Duration baseDelay() {
            return Duration.ofNanos(Math.round(baseDelaySeconds * 1e9));
        }

        public Duration maxDelay() {
            return Duration.ofNanos(Math.round(maxDelaySeconds * 1e9));
        }
    }
}
