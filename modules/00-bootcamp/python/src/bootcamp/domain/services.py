"""Application services: use cases that orchestrate domain objects and ports."""

import asyncio
from collections.abc import AsyncIterator, Sequence

from bootcamp.domain.errors import LlmError, RetryExhaustedError
from bootcamp.domain.models import BatchItemResult, BatchStatus, ChatPrompt, ChatReply
from bootcamp.domain.ports import LlmClient
from bootcamp.domain.retry import RetryPolicy, Sleep, retry_async


class ChatService:
    """Single-message chat, blocking or streaming."""

    def __init__(self, llm: LlmClient) -> None:
        self._llm = llm

    async def chat(self, prompt: ChatPrompt) -> ChatReply:
        reply = await self._llm.complete(prompt)
        return ChatReply(reply=reply, provider=self._llm.provider, model=self._llm.model)

    def stream(self, prompt: ChatPrompt) -> AsyncIterator[str]:
        return self._llm.stream(prompt)


class BatchChatService:
    """Send many messages concurrently with a concurrency limit and retries.

    Concurrency is bounded with an ``asyncio.Semaphore``: at most ``max_concurrency``
    requests are in flight at once, which protects the provider's rate limit.
    Results keep the input order even though requests complete out of order.
    """

    def __init__(
        self,
        llm: LlmClient,
        policy: RetryPolicy,
        default_max_concurrency: int,
        *,
        sleep: Sleep = asyncio.sleep,
    ) -> None:
        self._llm = llm
        self._policy = policy
        self._default_max_concurrency = default_max_concurrency
        self._sleep = sleep

    async def run(
        self, messages: Sequence[str], max_concurrency: int | None = None
    ) -> list[BatchItemResult]:
        semaphore = asyncio.Semaphore(max_concurrency or self._default_max_concurrency)

        async def process(index: int, message: str) -> BatchItemResult:
            async with semaphore:
                try:
                    reply, attempts = await retry_async(
                        lambda: self._llm.complete(ChatPrompt(message)),
                        self._policy,
                        sleep=self._sleep,
                    )
                except RetryExhaustedError as exc:
                    return BatchItemResult(index, BatchStatus.FAILED, None, exc.attempts, str(exc))
                except LlmError as exc:
                    return BatchItemResult(index, BatchStatus.FAILED, None, 1, str(exc))
                return BatchItemResult(index, BatchStatus.OK, reply, attempts, None)

        async with asyncio.TaskGroup() as group:
            tasks = [group.create_task(process(i, m)) for i, m in enumerate(messages)]
        return [task.result() for task in tasks]
