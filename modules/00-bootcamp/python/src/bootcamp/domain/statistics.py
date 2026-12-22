"""Percentile bootstrap confidence interval for the mean.

Algorithm (Efron, 1979):
1. Draw ``resamples`` samples of size n *with replacement* from the data.
2. Compute the mean of each resample -> the bootstrap distribution of the mean.
3. The (alpha/2, 1 - alpha/2) percentiles of that distribution bound the interval,
   where alpha = 1 - confidence.
"""

from collections.abc import Sequence

import numpy as np

from bootcamp.domain.errors import DomainValidationError
from bootcamp.domain.models import ConfidenceInterval

MAX_WORK = 5_000_000  # upper bound on resamples * n, to keep requests cheap


def bootstrap_confidence_interval(
    values: Sequence[float],
    confidence: float = 0.95,
    resamples: int = 2000,
    seed: int | None = None,
) -> ConfidenceInterval:
    data = np.asarray(values, dtype=np.float64)
    if data.ndim != 1 or data.size < 2:
        raise DomainValidationError("at least two values are required")
    if not np.all(np.isfinite(data)):
        raise DomainValidationError("values must be finite numbers")
    if not 0.0 < confidence < 1.0:
        raise DomainValidationError("confidence must be strictly between 0 and 1")
    if resamples < 100:
        raise DomainValidationError("resamples must be at least 100")
    if resamples * data.size > MAX_WORK:
        raise DomainValidationError(f"resamples x len(values) must not exceed {MAX_WORK}")

    rng = np.random.default_rng(seed)
    indices = rng.integers(0, data.size, size=(resamples, data.size))
    means = data[indices].mean(axis=1)

    alpha = 1.0 - confidence
    lower, upper = np.percentile(means, [100.0 * alpha / 2.0, 100.0 * (1.0 - alpha / 2.0)])
    return ConfidenceInterval(
        mean=float(data.mean()),
        lower=float(lower),
        upper=float(upper),
        confidence=confidence,
        resamples=resamples,
    )
