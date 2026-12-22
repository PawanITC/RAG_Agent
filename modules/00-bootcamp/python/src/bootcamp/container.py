"""Composition root: the only place that knows which adapter implements which port."""

from dataclasses import dataclass

from bootcamp.core.config import Settings
from bootcamp.domain.ports import LlmClient
from bootcamp.domain.retry import RetryPolicy
from bootcamp.domain.services import BatchChatService, ChatService
from bootcamp.infrastructure.llm.fake import FakeLlmClient
from bootcamp.infrastructure.llm.openai_compatible import OpenAICompatibleLlmClient


@dataclass(frozen=True, slots=True)
class Container:
    settings: Settings
    llm: LlmClient
    chat_service: ChatService
    batch_chat_service: BatchChatService


def build_llm_client(settings: Settings) -> LlmClient:
    if settings.llm_provider == "fake":
        return FakeLlmClient()
    return OpenAICompatibleLlmClient(
        base_url=settings.llm_base_url,
        api_key=settings.llm_api_key.get_secret_value(),
        model=settings.llm_model,
        timeout_seconds=settings.llm_timeout_seconds,
    )


def build_container(settings: Settings, llm: LlmClient | None = None) -> Container:
    llm = llm or build_llm_client(settings)
    policy = RetryPolicy(
        max_attempts=settings.retry_max_attempts,
        base_delay_seconds=settings.retry_base_delay_seconds,
        max_delay_seconds=settings.retry_max_delay_seconds,
    )
    return Container(
        settings=settings,
        llm=llm,
        chat_service=ChatService(llm),
        batch_chat_service=BatchChatService(llm, policy, settings.batch_max_concurrency),
    )
