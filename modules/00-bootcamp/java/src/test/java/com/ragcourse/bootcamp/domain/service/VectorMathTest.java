package com.ragcourse.bootcamp.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import com.ragcourse.bootcamp.domain.error.DomainValidationException;
import com.ragcourse.bootcamp.domain.model.SimilarityMetric;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class VectorMathTest {

    static Stream<Arguments> definitions() {
        return Stream.of(
                Arguments.of(new double[] {1, 0}, new double[] {0, 1}, SimilarityMetric.COSINE, 0.0),
                Arguments.of(new double[] {1, 2, 3}, new double[] {2, 4, 6}, SimilarityMetric.COSINE, 1.0),
                Arguments.of(new double[] {1, 0}, new double[] {-1, 0}, SimilarityMetric.COSINE, -1.0),
                Arguments.of(new double[] {1, 1}, new double[] {1, 0}, SimilarityMetric.COSINE, 1 / Math.sqrt(2)),
                Arguments.of(new double[] {1, 2, 3}, new double[] {4, 5, 6}, SimilarityMetric.DOT, 32.0),
                Arguments.of(new double[] {0, 0}, new double[] {3, 4}, SimilarityMetric.EUCLIDEAN, 5.0),
                Arguments.of(new double[] {1, 1}, new double[] {1, 1}, SimilarityMetric.EUCLIDEAN, 0.0));
    }

    @ParameterizedTest(name = "{2}({0}, {1}) = {3}")
    @MethodSource("definitions")
    void metricsMatchTheirDefinitions(double[] a, double[] b, SimilarityMetric metric, double expected) {
        assertThat(VectorMath.similarity(a, b, metric)).isCloseTo(expected, within(1e-12));
    }

    @Test
    void cosineIgnoresLengthButDotDoesNot() {
        double[] a = {1, 2};
        double[] scaled = {10, 20};
        double[] b = {2, 1};
        assertThat(VectorMath.similarity(scaled, b, SimilarityMetric.COSINE))
                .isCloseTo(VectorMath.similarity(a, b, SimilarityMetric.COSINE), within(1e-12));
        assertThat(VectorMath.similarity(scaled, b, SimilarityMetric.DOT))
                .isCloseTo(10 * VectorMath.similarity(a, b, SimilarityMetric.DOT), within(1e-9));
    }

    @Test
    void cosineIsClippedToValidRange() {
        double[] v = {0.1, 0.2, 0.3};
        assertThat(VectorMath.similarity(v, v, SimilarityMetric.COSINE)).isBetween(-1.0, 1.0);
    }

    static Stream<Arguments> invalidInputs() {
        return Stream.of(
                Arguments.of(new double[] {1, 2}, new double[] {1, 2, 3}, "same dimension"),
                Arguments.of(new double[] {0, 0}, new double[] {1, 1}, "zero vector"),
                Arguments.of(new double[] {}, new double[] {}, "non-empty"),
                Arguments.of(new double[] {Double.POSITIVE_INFINITY, 1}, new double[] {1, 1}, "finite"));
    }

    @ParameterizedTest
    @MethodSource("invalidInputs")
    void invalidInputsAreRejected(double[] a, double[] b, String message) {
        assertThatThrownBy(() -> VectorMath.similarity(a, b, SimilarityMetric.COSINE))
                .isInstanceOf(DomainValidationException.class)
                .hasMessageContaining(message);
    }
}
