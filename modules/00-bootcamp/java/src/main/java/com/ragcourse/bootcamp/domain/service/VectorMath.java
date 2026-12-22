package com.ragcourse.bootcamp.domain.service;

import com.ragcourse.bootcamp.domain.error.DomainValidationException;
import com.ragcourse.bootcamp.domain.model.SimilarityMetric;

/**
 * Vector similarity metrics used throughout retrieval.
 *
 * <pre>
 * cosine(a, b)    = (a . b) / (||a|| ||b||)   in [-1, 1], depends only on direction
 * dot(a, b)       = sum_i a_i b_i             depends on direction and length
 * euclidean(a, b) = ||a - b||_2               a distance: smaller means more similar
 * </pre>
 *
 * <p>Plain loops over {@code double[]} keep the maths visible. The JIT compiles them to tight
 * machine code; the Vector API ({@code jdk.incubator.vector}) can add explicit SIMD later.
 */
public final class VectorMath {

    private VectorMath() {
    }

    public static double similarity(double[] a, double[] b, SimilarityMetric metric) {
        requireValid(a, "a");
        requireValid(b, "b");
        if (a.length != b.length) {
            throw new DomainValidationException(
                    "vectors must have the same dimension (got %d and %d)".formatted(a.length, b.length));
        }
        return switch (metric) {
            case COSINE -> cosine(a, b);
            case DOT -> dot(a, b);
            case EUCLIDEAN -> euclidean(a, b);
        };
    }

    static double dot(double[] a, double[] b) {
        double sum = 0.0;
        for (int i = 0; i < a.length; i++) {
            sum += a[i] * b[i];
        }
        return sum;
    }

    static double norm(double[] v) {
        return Math.sqrt(dot(v, v));
    }

    private static double cosine(double[] a, double[] b) {
        double normA = norm(a);
        double normB = norm(b);
        if (normA == 0.0 || normB == 0.0) {
            throw new DomainValidationException("cosine similarity is undefined for a zero vector");
        }
        // Clip: floating-point rounding can push the value slightly outside [-1, 1].
        return Math.max(-1.0, Math.min(1.0, dot(a, b) / (normA * normB)));
    }

    private static double euclidean(double[] a, double[] b) {
        double sum = 0.0;
        for (int i = 0; i < a.length; i++) {
            double d = a[i] - b[i];
            sum += d * d;
        }
        return Math.sqrt(sum);
    }

    private static void requireValid(double[] v, String name) {
        if (v == null || v.length == 0) {
            throw new DomainValidationException("vector '%s' must be a non-empty list of numbers".formatted(name));
        }
        for (double x : v) {
            if (!Double.isFinite(x)) {
                throw new DomainValidationException("vector '%s' must contain only finite numbers".formatted(name));
            }
        }
    }
}
