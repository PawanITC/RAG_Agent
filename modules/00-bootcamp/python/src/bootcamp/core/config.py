"""Typed application settings, loaded from environment variables (12-factor config).

Every setting can be overridden with an environment variable prefixed ``BOOTCAMP_``,
for example ``BOOTCAMP_LLM_PROVIDER=openai``. The Java track reads the same variables.
"""

from functools import lru_cache
from typing import Literal

from pydantic import Field, SecretStr
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_prefix="BOOTCAMP_", env_file=".env", extra="ignore")

    app_name: str = "bootcamp-python"
    log_level: str = "INFO"

    # LLM provider. "fake" is deterministic and free; "openai" talks to any
    # OpenAI-compatible endpoint (OpenAI, Ollama, vLLM, LM Studio, ...).
    llm_provider: Literal["fake", "openai"] = "fake"
    llm_base_url: str = "http://localhost:11434/v1"
    llm_api_key: SecretStr = SecretStr("not-set")
    llm_model: str = "llama3.2"
    llm_timeout_seconds: float = Field(default=60.0, gt=0)

    # Batch chat: concurrency limit and retry policy.
    batch_max_concurrency: int = Field(default=4, ge=1, le=64)
    retry_max_attempts: int = Field(default=3, ge=1, le=10)
    retry_base_delay_seconds: float = Field(default=0.05, ge=0)
    retry_max_delay_seconds: float = Field(default=2.0, ge=0)


@lru_cache
def get_settings() -> Settings:
    """Settings are read once per process and then cached."""
    return Settings()
