package com.ragcourse.bootcamp.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import com.ragcourse.bootcamp.domain.error.DomainValidationException;
import com.ragcourse.bootcamp.domain.model.ConfidenceInterval;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class BootstrapStatisticsTest {

    private static final double[] SCORES = {0.62, 0.71, 0.58, 0.66, 0.74, 0.69, 0.61, 0.70};

    @Test
    void intervalBracketsTheSampleMean() {
        ConfidenceInterval ci = BootstrapStatistics.confidenceInterval(SCORES, 0.95, 2000, 7L);
        assertThat(ci.mean()).isCloseTo(0.66375, within(1e-12));
        assertThat(ci.lower()).isBetween(0.58, ci.mean());
        assertThat(ci.upper()).isBetween(ci.mean(), 0.74);
    }

    @Test
    void sameSeedGivesIdenticalResults() {
        assertThat(BootstrapStatistics.confidenceInterval(SCORES, 0.95, 2000, 42L))
                .isEqualTo(BootstrapStatistics.confidenceInterval(SCORES, 0.95, 2000, 42L));
    }

    @Test
    void higherConfidenceGivesAWiderInterval() {
        ConfidenceInterval ci95 = BootstrapStatistics.confidenceInterval(SCORES, 0.95, 5000, 1L);
        ConfidenceInterval ci99 = BootstrapStatistics.confidenceInterval(SCORES, 0.99, 5000, 1L);
        assertThat(ci99.upper() - ci99.lower()).isGreaterThan(ci95.upper() - ci95.lower());
    }

    @Test
    void constantDataHasZeroWidth() {
        ConfidenceInterval ci = BootstrapStatistics.confidenceInterval(new double[] {0.5, 0.5, 0.5, 0.5}, 0.95, 500, 3L);
        assertThat(ci.lower()).isEqualTo(0.5);
        assertThat(ci.upper()).isEqualTo(0.5);
    }

    @Test
    void percentileInterpolatesLinearlyLikeNumPy() {
        double[] sorted = {1, 2, 3, 4};
        assertThat(BootstrapStatistics.percentile(sorted, 0)).isEqualTo(1.0);
        assertThat(BootstrapStatistics.percentile(sorted, 50)).isEqualTo(2.5);
        assertThat(BootstrapStatistics.percentile(sorted, 100)).isEqualTo(4.0);
        assertThat(BootstrapStatistics.percentile(sorted, 25)).isCloseTo(1.75, within(1e-12));
    }

    @Test
    void invalidInputsAreRejected() {
        double[] many = new double[10_000];
        Arrays.fill(many, 0.1);
        assertRejected(new double[] {0.9}, 0.95, 2000, "at least two");
        assertRejected(new double[] {1.0, Double.NaN}, 0.95, 2000, "finite");
        assertRejected(SCORES, 1.0, 2000, "confidence");
        assertRejected(SCORES, 0.95, 10, "resamples");
        assertRejected(many, 0.95, 1000, "must not exceed");
    }

    private static void assertRejected(double[] values, double confidence, int resamples, String message) {
        assertThatThrownBy(() -> BootstrapStatistics.confidenceInterval(values, confidence, resamples, 1L))
                .isInstanceOf(DomainValidationException.class)
                .hasMessageContaining(message);
    }
}
