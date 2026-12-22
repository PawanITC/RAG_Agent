"""Adapter for any OpenAI-compatible Chat Completions endpoint.

Works with OpenAI, Ollama (``http://localhost:11434/v1``), vLLM, LM Studio and
other servers that implement ``POST {base_url}/chat/completions``.
"""

import json
from collections.abc import AsyncIterator
from typing import Any

import httpx2

from bootcamp.domain.errors import LlmError, TransientLlmError
from bootcamp.domain.models import ChatPrompt

_TRANSIENT_STATUS = {408, 409, 429, 500, 502, 503, 504}


class OpenAICompatibleLlmClient:
    provider = "openai"

    def __init__(
        self,
        *,
        base_url: str,
        api_key: str,
        model: str,
        timeout_seconds: float = 60.0,
        transport: httpx2.AsyncBaseTransport | None = None,
    ) -> None:
        self._model = model
        self._http = httpx2.AsyncClient(
            base_url=base_url,
            headers={"Authorization": f"Bearer {api_key}"},
            timeout=timeout_seconds,
            transport=transport,
        )

    @property
    def model(self) -> str:
        return self._model

    def _payload(self, prompt: ChatPrompt, *, stream: bool) -> dict[str, Any]:
        messages = []
        if prompt.system:
            messages.append({"role": "system", "content": prompt.system})
        messages.append({"role": "user", "content": prompt.message})
        return {"model": self._model, "messages": messages, "stream": stream}

    @staticmethod
    def _raise_for_status(response: httpx2.Response) -> None:
        if response.is_success:
            return
        message = f"provider returned HTTP {response.status_code}"
        if response.status_code in _TRANSIENT_STATUS:
            raise TransientLlmError(message)
        raise LlmError(message)

    async def complete(self, prompt: ChatPrompt) -> str:
        try:
            response = await self._http.post(
                "/chat/completions", json=self._payload(prompt, stream=False)
            )
        except httpx2.TransportError as exc:  # timeouts, connection errors
            raise TransientLlmError(f"provider unreachable: {exc!r}") from exc
        self._raise_for_status(response)
        try:
            content = response.json()["choices"][0]["message"]["content"]
        except (KeyError, IndexError, ValueError) as exc:
            raise LlmError("provider returned an unexpected response body") from exc
        return str(content or "")

    async def stream(self, prompt: ChatPrompt) -> AsyncIterator[str]:
        try:
            async with self._http.stream(
                "POST", "/chat/completions", json=self._payload(prompt, stream=True)
            ) as response:
                if not response.is_success:
                    await response.aread()
                    self._raise_for_status(response)
                async for line in response.aiter_lines():
                    if not line.startswith("data:"):
                        continue
                    data = line.removeprefix("data:").strip()
                    if data == "[DONE]":
                        return
                    choices = json.loads(data).get("choices") or [{}]
                    delta = choices[0].get("delta", {}).get("content")
                    if delta:
                        yield delta
        except httpx2.TransportError as exc:
            raise TransientLlmError(f"provider unreachable: {exc!r}") from exc

    async def aclose(self) -> None:
        await self._http.aclose()
