"""Map exceptions to RFC 9457 ``application/problem+json`` responses."""

import logging
from typing import Any

from fastapi import FastAPI, Request
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse

from bootcamp.domain.errors import (
    DomainValidationError,
    LlmError,
    RetryExhaustedError,
    TransientLlmError,
)

PROBLEM_JSON = "application/problem+json"
logger = logging.getLogger(__name__)


def problem(request: Request, status: int, title: str, detail: str, **extra: Any) -> JSONResponse:
    body = {
        "type": "about:blank",
        "title": title,
        "status": status,
        "detail": detail,
        "instance": request.url.path,
        **extra,
    }
    return JSONResponse(body, status_code=status, media_type=PROBLEM_JSON)


def register_exception_handlers(app: FastAPI) -> None:
    @app.exception_handler(RequestValidationError)
    async def on_request_validation(request: Request, exc: RequestValidationError) -> JSONResponse:
        errors = [
            {
                "field": ".".join(str(part) for part in error["loc"][1:]) or "body",
                "message": error["msg"],
            }
            for error in exc.errors()
        ]
        return problem(
            request, 422, "Invalid request", "The request failed validation.", errors=errors
        )

    @app.exception_handler(DomainValidationError)
    async def on_domain_validation(request: Request, exc: DomainValidationError) -> JSONResponse:
        return problem(request, 422, "Invalid request", str(exc))

    async def on_unavailable(request: Request, exc: Exception) -> JSONResponse:
        logger.warning("LLM provider unavailable: %s", exc)
        return problem(request, 503, "LLM provider unavailable", str(exc))

    # Starlette picks the handler for the most specific class in the exception's MRO,
    # so these win over the generic LlmError handler below.
    app.add_exception_handler(TransientLlmError, on_unavailable)
    app.add_exception_handler(RetryExhaustedError, on_unavailable)

    @app.exception_handler(LlmError)
    async def on_llm_error(request: Request, exc: LlmError) -> JSONResponse:
        logger.error("LLM provider error: %s", exc)
        return problem(request, 502, "LLM provider error", str(exc))
