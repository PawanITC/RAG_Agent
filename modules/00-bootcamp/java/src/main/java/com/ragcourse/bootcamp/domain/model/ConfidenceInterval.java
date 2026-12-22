package com.ragcourse.bootcamp.domain.model;

public record ConfidenceInterval(double mean, double lower, double upper, double confidence, int resamples) {
}
