"""Ports: the interfaces the domain needs from the outside world.

The domain depends only on these protocols. Adapters in ``bootcamp.infrastructure``
implement them, which keeps business logic testable without a network or a vendor SDK.
"""

from collections.abc import AsyncIterator
from typing import Protocol

from bootcamp.domain.models import ChatPrompt


class LlmClient(Protocol):
    """A chat-completion capable language model."""

    @property
    def provider(self) -> str: ...

    @property
    def model(self) -> str: ...

    async def complete(self, prompt: ChatPrompt) -> str:
        """Return the full reply. Raises ``TransientLlmError`` or ``LlmError``."""
        ...

    def stream(self, prompt: ChatPrompt) -> AsyncIterator[str]:
        """Yield the reply in chunks as the model produces them."""
        ...

    async def aclose(self) -> None:
        """Release network resources."""
        ...
