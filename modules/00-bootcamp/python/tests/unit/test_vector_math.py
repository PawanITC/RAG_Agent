import math

import pytest

from bootcamp.domain.errors import DomainValidationError
from bootcamp.domain.models import SimilarityMetric
from bootcamp.domain.vector_math import similarity


@pytest.mark.parametrize(
    ("a", "b", "metric", "expected"),
    [
        ([1, 0], [0, 1], SimilarityMetric.COSINE, 0.0),
        ([1, 2, 3], [2, 4, 6], SimilarityMetric.COSINE, 1.0),
        ([1, 0], [-1, 0], SimilarityMetric.COSINE, -1.0),
        ([1, 1], [1, 0], SimilarityMetric.COSINE, 1 / math.sqrt(2)),
        ([1, 2, 3], [4, 5, 6], SimilarityMetric.DOT, 32.0),
        ([0, 0], [3, 4], SimilarityMetric.EUCLIDEAN, 5.0),
        ([1, 1], [1, 1], SimilarityMetric.EUCLIDEAN, 0.0),
    ],
)
def test_metrics_match_their_definitions(
    a: list[float], b: list[float], metric: SimilarityMetric, expected: float
) -> None:
    assert similarity(a, b, metric) == pytest.approx(expected, abs=1e-12)


def test_cosine_ignores_vector_length_but_dot_does_not() -> None:
    a, b = [1.0, 2.0], [2.0, 1.0]
    scaled = [10.0, 20.0]
    cosine, dot = SimilarityMetric.COSINE, SimilarityMetric.DOT
    assert similarity(scaled, b, cosine) == pytest.approx(similarity(a, b, cosine))
    assert similarity(scaled, b, dot) == pytest.approx(10 * similarity(a, b, dot))


def test_cosine_is_clipped_to_valid_range() -> None:
    v = [0.1, 0.2, 0.3]
    assert -1.0 <= similarity(v, v, SimilarityMetric.COSINE) <= 1.0


@pytest.mark.parametrize(
    ("a", "b", "message"),
    [
        ([1, 2], [1, 2, 3], "same dimension"),
        ([0, 0], [1, 1], "zero vector"),
        ([], [], "non-empty"),
        ([math.inf, 1], [1, 1], "finite"),
    ],
)
def test_invalid_inputs_are_rejected(a: list[float], b: list[float], message: str) -> None:
    with pytest.raises(DomainValidationError, match=message):
        similarity(a, b, SimilarityMetric.COSINE)
