"""FastAPI dependency providers. Tests override these to inject fakes."""

from typing import Annotated, cast

from fastapi import Depends, Request

from bootcamp.container import Container
from bootcamp.domain.services import BatchChatService, ChatService


def get_container(request: Request) -> Container:
    return cast(Container, request.app.state.container)


def get_chat_service(container: Annotated[Container, Depends(get_container)]) -> ChatService:
    return container.chat_service


def get_batch_chat_service(
    container: Annotated[Container, Depends(get_container)],
) -> BatchChatService:
    return container.batch_chat_service


ChatServiceDep = Annotated[ChatService, Depends(get_chat_service)]
BatchChatServiceDep = Annotated[BatchChatService, Depends(get_batch_chat_service)]
