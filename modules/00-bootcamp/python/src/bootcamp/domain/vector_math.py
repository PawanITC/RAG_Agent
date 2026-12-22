"""Vector similarity metrics used throughout retrieval.

cosine(a, b)    = (a . b) / (||a|| ||b||)     in [-1, 1], depends only on direction
dot(a, b)       = sum_i a_i b_i               depends on direction and length
euclidean(a, b) = ||a - b||_2                 a distance: smaller means more similar
"""

from collections.abc import Sequence

import numpy as np
import numpy.typing as npt

from bootcamp.domain.errors import DomainValidationError
from bootcamp.domain.models import SimilarityMetric

Vector = npt.NDArray[np.float64]


def _as_vector(values: Sequence[float], name: str) -> Vector:
    vector = np.asarray(values, dtype=np.float64)
    if vector.ndim != 1 or vector.size == 0:
        raise DomainValidationError(f"vector '{name}' must be a non-empty list of numbers")
    if not np.all(np.isfinite(vector)):
        raise DomainValidationError(f"vector '{name}' must contain only finite numbers")
    return vector


def similarity(a: Sequence[float], b: Sequence[float], metric: SimilarityMetric) -> float:
    va, vb = _as_vector(a, "a"), _as_vector(b, "b")
    if va.shape != vb.shape:
        raise DomainValidationError(
            f"vectors must have the same dimension (got {va.size} and {vb.size})"
        )
    match metric:
        case SimilarityMetric.COSINE:
            norm_a, norm_b = np.linalg.norm(va), np.linalg.norm(vb)
            if norm_a == 0.0 or norm_b == 0.0:
                raise DomainValidationError("cosine similarity is undefined for a zero vector")
            # Clip: floating-point rounding can push the value slightly outside [-1, 1].
            return float(np.clip(np.dot(va, vb) / (norm_a * norm_b), -1.0, 1.0))
        case SimilarityMetric.DOT:
            return float(np.dot(va, vb))
        case SimilarityMetric.EUCLIDEAN:
            return float(np.linalg.norm(va - vb))
