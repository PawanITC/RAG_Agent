import asyncio
from collections.abc import AsyncIterator

from bootcamp.domain.errors import LlmError
from bootcamp.domain.models import BatchStatus, ChatPrompt
from bootcamp.domain.retry import RetryPolicy
from bootcamp.domain.services import BatchChatService, ChatService
from bootcamp.infrastructure.llm.fake import FakeLlmClient


async def no_sleep(_: float) -> None:
    return None


class ConcurrencyTrackingLlm(FakeLlmClient):
    """Records the maximum number of overlapping ``complete`` calls."""

    def __init__(self) -> None:
        super().__init__()
        self.in_flight = 0
        self.max_in_flight = 0

    async def complete(self, prompt: ChatPrompt) -> str:
        self.in_flight += 1
        self.max_in_flight = max(self.max_in_flight, self.in_flight)
        try:
            await asyncio.sleep(0.01)
            return await super().complete(prompt)
        finally:
            self.in_flight -= 1


class BrokenLlm(FakeLlmClient):
    async def complete(self, prompt: ChatPrompt) -> str:
        raise LlmError("invalid api key")

    async def stream(self, prompt: ChatPrompt) -> AsyncIterator[str]:
        raise LlmError("invalid api key")
        yield ""  # pragma: no cover - makes this an async generator


def test_chat_service_reports_provider_and_model() -> None:
    reply = asyncio.run(ChatService(FakeLlmClient()).chat(ChatPrompt("hi")))
    assert (reply.reply, reply.provider, reply.model) == ("Echo: hi", "fake", "fake-echo")


def test_batch_keeps_input_order() -> None:
    service = BatchChatService(FakeLlmClient(), RetryPolicy(), 4, sleep=no_sleep)
    results = asyncio.run(service.run(["a", "b", "c", "d", "e"]))
    assert [r.index for r in results] == [0, 1, 2, 3, 4]
    assert [r.reply for r in results] == [f"Echo: {m}" for m in "abcde"]


def test_batch_never_exceeds_the_concurrency_limit() -> None:
    llm = ConcurrencyTrackingLlm()
    service = BatchChatService(llm, RetryPolicy(), 10, sleep=no_sleep)
    asyncio.run(service.run([f"m{i}" for i in range(20)], max_concurrency=3))
    assert llm.max_in_flight == 3


def test_batch_uses_default_concurrency_when_not_given() -> None:
    llm = ConcurrencyTrackingLlm()
    asyncio.run(BatchChatService(llm, RetryPolicy(), 2, sleep=no_sleep).run(["a", "b", "c", "d"]))
    assert llm.max_in_flight == 2


def test_batch_retries_and_isolates_failures() -> None:
    service = BatchChatService(FakeLlmClient(), RetryPolicy(max_attempts=3), 2, sleep=no_sleep)
    flaky, failed, ok = asyncio.run(service.run(["flaky: x", "fail: y", "z"]))
    assert (flaky.status, flaky.attempts) == (BatchStatus.OK, 2)
    assert (failed.status, failed.attempts, failed.reply) == (BatchStatus.FAILED, 3, None)
    assert failed.error is not None
    assert "3 attempts" in failed.error
    assert (ok.status, ok.attempts) == (BatchStatus.OK, 1)


def test_batch_reports_non_retryable_errors_after_one_attempt() -> None:
    service = BatchChatService(BrokenLlm(), RetryPolicy(), 2, sleep=no_sleep)
    [result] = asyncio.run(service.run(["x"]))
    assert (result.status, result.attempts, result.error) == (
        BatchStatus.FAILED,
        1,
        "invalid api key",
    )
