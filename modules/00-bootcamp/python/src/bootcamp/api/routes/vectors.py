from fastapi import APIRouter

from bootcamp.api.schemas import SimilarityRequest, SimilarityResponse
from bootcamp.domain import vector_math

router = APIRouter(prefix="/vectors", tags=["vectors"])


@router.post("/similarity", operation_id="vectorSimilarity")
async def similarity(body: SimilarityRequest) -> SimilarityResponse:
    value = vector_math.similarity(body.a, body.b, body.metric)
    return SimilarityResponse(metric=body.metric, value=value)
