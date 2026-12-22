"""A deterministic, offline LLM used by tests, CI and local development.

Behaviour (identical in the Java track):
- replies ``"Echo: <message>"``
- ``"fail: ..."``  always raises ``TransientLlmError``
- ``"flaky: ..."`` raises ``TransientLlmError`` on every odd-numbered call for that message,
  so the first attempt fails and the retry succeeds
"""

import asyncio
from collections import Counter
from collections.abc import AsyncIterator

from bootcamp.domain.errors import TransientLlmError
from bootcamp.domain.models import ChatPrompt


class FakeLlmClient:
    provider = "fake"
    model = "fake-echo"

    def __init__(self) -> None:
        self._calls: Counter[str] = Counter()

    def _simulate_failures(self, message: str) -> None:
        if message.startswith("fail:"):
            raise TransientLlmError("simulated persistent outage")
        if message.startswith("flaky:"):
            self._calls[message] += 1
            if self._calls[message] % 2 == 1:
                raise TransientLlmError("simulated transient failure")

    @staticmethod
    def _reply(prompt: ChatPrompt) -> str:
        return f"Echo: {prompt.message}"

    async def complete(self, prompt: ChatPrompt) -> str:
        self._simulate_failures(prompt.message)
        await asyncio.sleep(0)  # behave like real I/O: yield control to the event loop
        return self._reply(prompt)

    async def stream(self, prompt: ChatPrompt) -> AsyncIterator[str]:
        self._simulate_failures(prompt.message)
        words = self._reply(prompt).split(" ")
        for i, word in enumerate(words):
            await asyncio.sleep(0)
            yield word if i == len(words) - 1 else word + " "

    async def aclose(self) -> None:
        return None
