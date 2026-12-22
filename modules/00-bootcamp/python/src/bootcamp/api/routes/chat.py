import json
from collections.abc import AsyncIterator

from fastapi import APIRouter
from fastapi.responses import StreamingResponse

from bootcamp.api.dependencies import BatchChatServiceDep, ChatServiceDep
from bootcamp.api.schemas import (
    BatchChatRequest,
    BatchChatResponse,
    BatchItem,
    ChatRequest,
    ChatResponse,
)
from bootcamp.domain.errors import LlmError

router = APIRouter(prefix="/chat", tags=["chat"])


def _sse(data: object, event: str | None = None) -> str:
    prefix = f"event: {event}\n" if event else ""
    return f"{prefix}data: {json.dumps(data)}\n\n"


@router.post("", operation_id="chat")
async def chat(body: ChatRequest, service: ChatServiceDep) -> ChatResponse:
    reply = await service.chat(body.to_prompt())
    return ChatResponse(reply=reply.reply, provider=reply.provider, model=reply.model)


@router.post(
    "/stream",
    operation_id="chatStream",
    response_class=StreamingResponse,
    responses={200: {"content": {"text/event-stream": {}}}},
)
async def chat_stream(body: ChatRequest, service: ChatServiceDep) -> StreamingResponse:
    async def events() -> AsyncIterator[str]:
        try:
            async for chunk in service.stream(body.to_prompt()):
                yield _sse({"delta": chunk})
        except LlmError as exc:  # headers are already sent, so report the error in-band
            yield _sse({"detail": str(exc)}, event="error")
            return
        yield _sse({}, event="done")

    return StreamingResponse(
        events(), media_type="text/event-stream", headers={"Cache-Control": "no-cache"}
    )


@router.post("/batch", operation_id="chatBatch")
async def chat_batch(body: BatchChatRequest, service: BatchChatServiceDep) -> BatchChatResponse:
    results = await service.run(body.messages, body.max_concurrency)
    return BatchChatResponse(results=[BatchItem.from_domain(r) for r in results])
