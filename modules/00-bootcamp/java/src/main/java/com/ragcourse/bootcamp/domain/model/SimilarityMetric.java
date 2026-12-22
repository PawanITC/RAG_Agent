package com.ragcourse.bootcamp.domain.model;

import java.util.Locale;

public enum SimilarityMetric {
    COSINE,
    DOT,
    EUCLIDEAN;

    public static SimilarityMetric fromWireValue(String value) {
        return valueOf(value.toUpperCase(Locale.ROOT));
    }

    public String wireValue() {
        return name().toLowerCase(Locale.ROOT);
    }
}
