import asyncio

import pytest

from bootcamp.domain.errors import TransientLlmError
from bootcamp.domain.models import ChatPrompt
from bootcamp.infrastructure.llm.fake import FakeLlmClient


async def collect(llm: FakeLlmClient, message: str) -> list[str]:
    return [chunk async for chunk in llm.stream(ChatPrompt(message))]


def test_echoes_the_message() -> None:
    assert asyncio.run(FakeLlmClient().complete(ChatPrompt("hello"))) == "Echo: hello"


def test_stream_chunks_join_to_the_full_reply() -> None:
    chunks = asyncio.run(collect(FakeLlmClient(), "one two three"))
    assert len(chunks) == 4
    assert "".join(chunks) == "Echo: one two three"


def test_flaky_messages_fail_on_odd_calls_only() -> None:
    llm = FakeLlmClient()
    with pytest.raises(TransientLlmError):
        asyncio.run(llm.complete(ChatPrompt("flaky: x")))
    assert asyncio.run(llm.complete(ChatPrompt("flaky: x"))) == "Echo: flaky: x"
    with pytest.raises(TransientLlmError):
        asyncio.run(llm.complete(ChatPrompt("flaky: x")))


def test_fail_messages_always_fail() -> None:
    llm = FakeLlmClient()
    for _ in range(3):
        with pytest.raises(TransientLlmError):
            asyncio.run(llm.complete(ChatPrompt("fail: x")))
