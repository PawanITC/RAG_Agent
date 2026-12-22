"""Retry with exponential backoff and full jitter.

Backoff for attempt ``n`` (1-based) is drawn uniformly from
``[0, min(max_delay, base_delay * 2 ** (n - 1))]``. Randomising the whole delay
("full jitter") stops many clients from retrying in lock-step after an outage.
"""

import asyncio
import random
from collections.abc import Awaitable, Callable
from dataclasses import dataclass

from bootcamp.domain.errors import RetryExhaustedError, TransientLlmError

Sleep = Callable[[float], Awaitable[None]]


@dataclass(frozen=True, slots=True)
class RetryPolicy:
    max_attempts: int = 3
    base_delay_seconds: float = 0.05
    max_delay_seconds: float = 2.0

    def __post_init__(self) -> None:
        if self.max_attempts < 1:
            raise ValueError("max_attempts must be at least 1")

    def backoff(self, attempt: int, rng: random.Random) -> float:
        cap = min(self.max_delay_seconds, self.base_delay_seconds * 2 ** (attempt - 1))
        return rng.uniform(0.0, cap)


async def retry_async[T](
    operation: Callable[[], Awaitable[T]],
    policy: RetryPolicy,
    *,
    sleep: Sleep = asyncio.sleep,
    rng: random.Random | None = None,
) -> tuple[T, int]:
    """Run ``operation``, retrying on ``TransientLlmError``.

    Returns ``(result, attempts_used)``. Raises ``RetryExhaustedError`` when every
    attempt failed. Non-transient errors are not retried.
    """
    rng = rng or random.Random()
    attempt = 1
    while True:
        try:
            return await operation(), attempt
        except TransientLlmError as exc:
            if attempt >= policy.max_attempts:
                raise RetryExhaustedError(attempt, exc) from exc
            await sleep(policy.backoff(attempt, rng))
            attempt += 1
