from fastapi import APIRouter
from starlette.concurrency import run_in_threadpool

from bootcamp.api.schemas import BootstrapRequest, BootstrapResponse
from bootcamp.domain.statistics import bootstrap_confidence_interval

router = APIRouter(prefix="/statistics", tags=["statistics"])


@router.post("/bootstrap-ci", operation_id="bootstrapConfidenceInterval")
async def bootstrap_ci(body: BootstrapRequest) -> BootstrapResponse:
    # CPU-bound work runs in a worker thread so it never blocks the event loop.
    ci = await run_in_threadpool(
        bootstrap_confidence_interval, body.values, body.confidence, body.resamples, body.seed
    )
    return BootstrapResponse.from_domain(ci)
