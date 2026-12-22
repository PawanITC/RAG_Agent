import asyncio
import random

import pytest

from bootcamp.domain.errors import LlmError, RetryExhaustedError, TransientLlmError
from bootcamp.domain.retry import RetryPolicy, retry_async


class RecordingSleep:
    def __init__(self) -> None:
        self.delays: list[float] = []

    async def __call__(self, seconds: float) -> None:
        self.delays.append(seconds)


def failing_then_ok(failures: int, error: Exception) -> tuple[list[int], object]:
    calls: list[int] = []

    async def operation() -> str:
        calls.append(1)
        if len(calls) <= failures:
            raise error
        return "ok"

    return calls, operation


def test_success_on_first_attempt_does_not_sleep() -> None:
    sleep = RecordingSleep()
    _, op = failing_then_ok(0, TransientLlmError("x"))
    result = asyncio.run(retry_async(op, RetryPolicy(), sleep=sleep))  # type: ignore[arg-type]
    assert result == ("ok", 1)
    assert sleep.delays == []


def test_transient_failure_is_retried_until_success() -> None:
    sleep = RecordingSleep()
    calls, op = failing_then_ok(2, TransientLlmError("x"))
    result = asyncio.run(retry_async(op, RetryPolicy(max_attempts=3), sleep=sleep))  # type: ignore[arg-type]
    assert result == ("ok", 3)
    assert len(calls) == 3
    assert len(sleep.delays) == 2


def test_gives_up_after_max_attempts() -> None:
    sleep = RecordingSleep()
    calls, op = failing_then_ok(99, TransientLlmError("down"))
    with pytest.raises(RetryExhaustedError) as info:
        asyncio.run(retry_async(op, RetryPolicy(max_attempts=3), sleep=sleep))  # type: ignore[arg-type]
    assert info.value.attempts == 3
    assert len(calls) == 3
    assert "down" in str(info.value)


def test_non_transient_errors_are_not_retried() -> None:
    calls, op = failing_then_ok(99, LlmError("bad request"))
    with pytest.raises(LlmError):
        asyncio.run(retry_async(op, RetryPolicy(), sleep=RecordingSleep()))  # type: ignore[arg-type]
    assert len(calls) == 1


def test_backoff_uses_full_jitter_below_an_exponential_cap() -> None:
    policy = RetryPolicy(base_delay_seconds=0.1, max_delay_seconds=1.0)
    rng = random.Random(0)
    for attempt, cap in [(1, 0.1), (2, 0.2), (3, 0.4), (4, 0.8), (5, 1.0), (10, 1.0)]:
        delays = [policy.backoff(attempt, rng) for _ in range(200)]
        assert all(0.0 <= d <= cap for d in delays)
        assert max(delays) > cap / 2  # jitter really spreads over the range


def test_policy_requires_at_least_one_attempt() -> None:
    with pytest.raises(ValueError, match="at least 1"):
        RetryPolicy(max_attempts=0)
