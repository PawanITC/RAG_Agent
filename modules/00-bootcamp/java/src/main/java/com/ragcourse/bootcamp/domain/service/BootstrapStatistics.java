package com.ragcourse.bootcamp.domain.service;

import com.ragcourse.bootcamp.domain.error.DomainValidationException;
import com.ragcourse.bootcamp.domain.model.ConfidenceInterval;
import java.util.Arrays;
import java.util.SplittableRandom;
import java.util.random.RandomGenerator;

/**
 * Percentile bootstrap confidence interval for the mean (Efron, 1979).
 *
 * <ol>
 *   <li>Draw {@code resamples} samples of size n <i>with replacement</i> from the data.</li>
 *   <li>Compute the mean of each resample: the bootstrap distribution of the mean.</li>
 *   <li>The (alpha/2, 1 - alpha/2) percentiles of that distribution bound the interval.</li>
 * </ol>
 */
public final class BootstrapStatistics {

    /** Upper bound on {@code resamples * n}, to keep requests cheap. */
    public static final long MAX_WORK = 5_000_000L;

    private BootstrapStatistics() {
    }

    public static ConfidenceInterval confidenceInterval(double[] values, double confidence, int resamples, Long seed) {
        if (values == null || values.length < 2) {
            throw new DomainValidationException("at least two values are required");
        }
        if (Arrays.stream(values).anyMatch(v -> !Double.isFinite(v))) {
            throw new DomainValidationException("values must be finite numbers");
        }
        if (!(confidence > 0.0 && confidence < 1.0)) {
            throw new DomainValidationException("confidence must be strictly between 0 and 1");
        }
        if (resamples < 100) {
            throw new DomainValidationException("resamples must be at least 100");
        }
        if ((long) resamples * values.length > MAX_WORK) {
            throw new DomainValidationException("resamples x len(values) must not exceed " + MAX_WORK);
        }

        RandomGenerator random = seed == null ? new SplittableRandom() : new SplittableRandom(seed);
        int n = values.length;
        double[] means = new double[resamples];
        for (int r = 0; r < resamples; r++) {
            double sum = 0.0;
            for (int i = 0; i < n; i++) {
                sum += values[random.nextInt(n)];
            }
            means[r] = sum / n;
        }
        Arrays.sort(means);

        double alpha = 1.0 - confidence;
        double lower = percentile(means, 100.0 * alpha / 2.0);
        double upper = percentile(means, 100.0 * (1.0 - alpha / 2.0));
        return new ConfidenceInterval(Arrays.stream(values).average().orElseThrow(), lower, upper, confidence, resamples);
    }

    /** Linear interpolation between closest ranks - the same default as NumPy's {@code percentile}. */
    static double percentile(double[] sorted, double percent) {
        double rank = percent / 100.0 * (sorted.length - 1);
        int lo = (int) Math.floor(rank);
        int hi = (int) Math.ceil(rank);
        double fraction = rank - lo;
        return sorted[lo] + fraction * (sorted[hi] - sorted[lo]);
    }
}
