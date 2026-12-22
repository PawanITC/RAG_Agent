package com.ragcourse.bootcamp.api.dto;

import com.ragcourse.bootcamp.domain.model.ConfidenceInterval;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Request/response bodies for the vector and statistics endpoints. */
public final class MathDtos {

    private MathDtos() {
    }

    public record SimilarityRequest(
            @NotNull @Size(min = 1, max = 8192) List<@NotNull Double> a,
            @NotNull @Size(min = 1, max = 8192) List<@NotNull Double> b,
            @Pattern(regexp = "cosine|dot|euclidean") String metric) {

        public String metricOrDefault() {
            return metric == null ? "cosine" : metric;
        }
    }

    public record SimilarityResponse(String metric, double value) {
    }

    public record BootstrapRequest(
            @NotNull @Size(min = 2, max = 10_000) List<@NotNull Double> values,
            @DecimalMin(value = "0", inclusive = false) @DecimalMax(value = "1", inclusive = false) Double confidence,
            @Min(100) @Max(20_000) Integer resamples,
            Long seed) {

        public double confidenceOrDefault() {
            return confidence == null ? 0.95 : confidence;
        }

        public int resamplesOrDefault() {
            return resamples == null ? 2000 : resamples;
        }
    }

    public record BootstrapResponse(double mean, double lower, double upper, double confidence, int resamples) {
        public static BootstrapResponse from(ConfidenceInterval ci) {
            return new BootstrapResponse(ci.mean(), ci.lower(), ci.upper(), ci.confidence(), ci.resamples());
        }
    }

    public static double[] toArray(List<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).toArray();
    }
}
