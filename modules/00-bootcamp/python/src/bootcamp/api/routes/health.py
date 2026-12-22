from fastapi import APIRouter

from bootcamp.api.schemas import HealthResponse

router = APIRouter(tags=["health"])


@router.get("/health", operation_id="health")
async def health() -> HealthResponse:
    return HealthResponse(status="UP")
