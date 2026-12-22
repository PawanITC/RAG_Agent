"""BDD wiring.

The same step definitions run in two modes:
- in-process (default): against the FastAPI app via TestClient;
- black-box: set BOOTCAMP_BASE_URL (e.g. http://localhost:8080) to run the shared
  features against any running container - including the Java service.
"""

import os
from collections.abc import Iterator

import httpx2
import pytest
from fastapi.testclient import TestClient

from bootcamp.core.config import Settings
from bootcamp.main import create_app
from tests.bdd.steps.batch_steps import *
from tests.bdd.steps.chat_steps import *
from tests.bdd.steps.common_steps import *
from tests.bdd.steps.health_steps import *
from tests.bdd.steps.statistics_steps import *
from tests.bdd.steps.vector_steps import *


@pytest.fixture
def api() -> Iterator[httpx2.Client]:
    base_url = os.getenv("BOOTCAMP_BASE_URL")
    if base_url:
        with httpx2.Client(base_url=base_url, timeout=30.0) as client:
            yield client
        return
    settings = Settings(llm_provider="fake", retry_base_delay_seconds=0.0, log_level="WARNING")
    with TestClient(create_app(settings)) as client:
        yield client
