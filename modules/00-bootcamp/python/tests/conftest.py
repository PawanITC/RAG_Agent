from collections.abc import Iterator
from pathlib import Path

import pytest
from fastapi.testclient import TestClient

from bootcamp.core.config import Settings
from bootcamp.main import create_app

MODULE_ROOT = Path(__file__).resolve().parents[2]  # modules/00-bootcamp
SHARED_DIR = MODULE_ROOT / "shared"


@pytest.fixture
def settings() -> Settings:
    """Deterministic test settings: fake LLM and no retry delays."""
    return Settings(llm_provider="fake", retry_base_delay_seconds=0.0, log_level="WARNING")


@pytest.fixture
def client(settings: Settings) -> Iterator[TestClient]:
    with TestClient(create_app(settings)) as test_client:
        yield test_client
