"""Adapter tests with httpx2.MockTransport: real HTTP code paths, no network."""

import asyncio
import json
from collections.abc import Callable

import httpx2
import pytest

from bootcamp.domain.errors import LlmError, TransientLlmError
from bootcamp.domain.models import ChatPrompt
from bootcamp.infrastructure.llm.openai_compatible import OpenAICompatibleLlmClient

Handler = Callable[[httpx2.Request], httpx2.Response]


def make_client(handler: Handler) -> OpenAICompatibleLlmClient:
    return OpenAICompatibleLlmClient(
        base_url="http://llm.test/v1",
        api_key="secret",
        model="test-model",
        transport=httpx2.MockTransport(handler),
    )


def run_complete(handler: Handler, prompt: ChatPrompt) -> str:
    async def scenario() -> str:
        client = make_client(handler)
        try:
            return await client.complete(prompt)
        finally:
            await client.aclose()

    return asyncio.run(scenario())


def test_complete_sends_openai_payload_and_returns_content() -> None:
    seen: dict[str, object] = {}

    def handler(request: httpx2.Request) -> httpx2.Response:
        seen["url"] = str(request.url)
        seen["auth"] = request.headers["authorization"]
        seen["body"] = json.loads(request.content)
        return httpx2.Response(200, json={"choices": [{"message": {"content": "hi there"}}]})

    reply = run_complete(handler, ChatPrompt("hello", system="be brief"))

    assert reply == "hi there"
    assert seen["url"] == "http://llm.test/v1/chat/completions"
    assert seen["auth"] == "Bearer secret"
    assert seen["body"] == {
        "model": "test-model",
        "stream": False,
        "messages": [
            {"role": "system", "content": "be brief"},
            {"role": "user", "content": "hello"},
        ],
    }


@pytest.mark.parametrize(
    ("status", "error"),
    [(429, TransientLlmError), (503, TransientLlmError), (400, LlmError), (401, LlmError)],
)
def test_http_errors_are_classified(status: int, error: type[Exception]) -> None:
    with pytest.raises(error) as info:
        run_complete(lambda _: httpx2.Response(status), ChatPrompt("x"))
    if error is LlmError:
        assert not isinstance(info.value, TransientLlmError)


def test_connection_errors_are_transient() -> None:
    def handler(request: httpx2.Request) -> httpx2.Response:
        raise httpx2.ConnectError("refused", request=request)

    with pytest.raises(TransientLlmError):
        run_complete(handler, ChatPrompt("x"))


def test_unexpected_body_is_a_provider_error() -> None:
    with pytest.raises(LlmError):
        run_complete(lambda _: httpx2.Response(200, json={"oops": True}), ChatPrompt("x"))


def test_stream_parses_server_sent_events() -> None:
    events = [
        {"choices": [{"delta": {"role": "assistant"}}]},
        {"choices": [{"delta": {"content": "Hel"}}]},
        {"choices": [{"delta": {"content": "lo"}}]},
    ]
    body = "".join(f"data: {json.dumps(e)}\n\n" for e in events) + "data: [DONE]\n\n"

    def handler(request: httpx2.Request) -> httpx2.Response:
        assert json.loads(request.content)["stream"] is True
        return httpx2.Response(200, text=body, headers={"content-type": "text/event-stream"})

    async def scenario() -> list[str]:
        client = make_client(handler)
        try:
            return [chunk async for chunk in client.stream(ChatPrompt("x"))]
        finally:
            await client.aclose()

    assert asyncio.run(scenario()) == ["Hel", "lo"]
