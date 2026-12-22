import pytest

from bootcamp.domain.errors import DomainValidationError
from bootcamp.domain.statistics import bootstrap_confidence_interval

SCORES = [0.62, 0.71, 0.58, 0.66, 0.74, 0.69, 0.61, 0.70]


def test_interval_brackets_the_sample_mean() -> None:
    ci = bootstrap_confidence_interval(SCORES, seed=7)
    assert ci.mean == pytest.approx(0.66375)
    assert min(SCORES) <= ci.lower <= ci.mean <= ci.upper <= max(SCORES)


def test_same_seed_gives_identical_results() -> None:
    first = bootstrap_confidence_interval(SCORES, seed=42)
    second = bootstrap_confidence_interval(SCORES, seed=42)
    assert first == second


def test_higher_confidence_gives_a_wider_interval() -> None:
    ci95 = bootstrap_confidence_interval(SCORES, confidence=0.95, resamples=5000, seed=1)
    ci99 = bootstrap_confidence_interval(SCORES, confidence=0.99, resamples=5000, seed=1)
    assert ci99.upper - ci99.lower > ci95.upper - ci95.lower


def test_constant_data_has_zero_width() -> None:
    ci = bootstrap_confidence_interval([0.5, 0.5, 0.5, 0.5], seed=3)
    assert ci.lower == ci.upper == pytest.approx(0.5)


@pytest.mark.parametrize(
    ("kwargs", "message"),
    [
        ({"values": [0.9]}, "at least two"),
        ({"values": [1.0, float("nan")]}, "finite"),
        ({"values": SCORES, "confidence": 1.0}, "confidence"),
        ({"values": SCORES, "resamples": 10}, "resamples"),
        ({"values": [0.1] * 10_000, "resamples": 1000}, "must not exceed"),
    ],
)
def test_invalid_inputs_are_rejected(kwargs: dict[str, object], message: str) -> None:
    with pytest.raises(DomainValidationError, match=message):
        bootstrap_confidence_interval(**kwargs)  # type: ignore[arg-type]
