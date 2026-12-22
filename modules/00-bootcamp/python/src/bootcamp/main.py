"""Application factory.

Run locally:   uvicorn bootcamp.main:create_app --factory --reload
In Docker:     see ../Dockerfile
"""

from collections.abc import AsyncIterator
from contextlib import asynccontextmanager

from fastapi import FastAPI

from bootcamp import __version__
from bootcamp.api.errors import register_exception_handlers
from bootcamp.api.middleware import RequestIdMiddleware
from bootcamp.api.routes import chat, health, statistics, vectors
from bootcamp.container import build_container
from bootcamp.core.config import Settings, get_settings
from bootcamp.core.logging import configure_logging
from bootcamp.domain.ports import LlmClient


def create_app(settings: Settings | None = None, llm: LlmClient | None = None) -> FastAPI:
    settings = settings or get_settings()
    configure_logging(settings.log_level)

    @asynccontextmanager
    async def lifespan(app: FastAPI) -> AsyncIterator[None]:
        container = build_container(settings, llm)
        app.state.container = container
        try:
            yield
        finally:
            await container.llm.aclose()

    app = FastAPI(
        title="RAG Course - Module 0 Bootcamp (Python track)",
        version=__version__,
        lifespan=lifespan,
    )
    app.add_middleware(RequestIdMiddleware)
    register_exception_handlers(app)
    for module in (health, chat, vectors, statistics):
        app.include_router(module.router)
    return app
