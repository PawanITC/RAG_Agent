"""Request/response schemas (the shared OpenAPI contract, expressed with Pydantic)."""

from typing import Annotated, Literal

from pydantic import AfterValidator, BaseModel, Field, StringConstraints

from bootcamp.domain.models import (
    BatchItemResult,
    ChatPrompt,
    ConfidenceInterval,
    SimilarityMetric,
)


def _not_blank(value: str) -> str:
    if not value.strip():
        raise ValueError("must not be blank")
    return value


MessageText = Annotated[
    str, StringConstraints(min_length=1, max_length=8000), AfterValidator(_not_blank)
]


class HealthResponse(BaseModel):
    status: Literal["UP", "DOWN"]


class ChatRequest(BaseModel):
    message: MessageText
    system: Annotated[str, StringConstraints(max_length=4000)] | None = None

    def to_prompt(self) -> ChatPrompt:
        return ChatPrompt(message=self.message, system=self.system)


class ChatResponse(BaseModel):
    reply: str
    provider: str
    model: str


class BatchChatRequest(BaseModel):
    messages: Annotated[list[MessageText], Field(min_length=1, max_length=100)]
    max_concurrency: Annotated[int, Field(ge=1, le=64)] | None = None


class BatchItem(BaseModel):
    index: int
    status: Literal["ok", "failed"]
    reply: str | None
    attempts: int
    error: str | None

    @classmethod
    def from_domain(cls, result: BatchItemResult) -> "BatchItem":
        return cls(
            index=result.index,
            status=result.status.value,
            reply=result.reply,
            attempts=result.attempts,
            error=result.error,
        )


class BatchChatResponse(BaseModel):
    results: list[BatchItem]


Vector = Annotated[list[float], Field(min_length=1, max_length=8192)]


class SimilarityRequest(BaseModel):
    a: Vector
    b: Vector
    metric: SimilarityMetric = SimilarityMetric.COSINE


class SimilarityResponse(BaseModel):
    metric: SimilarityMetric
    value: float


class BootstrapRequest(BaseModel):
    values: Annotated[list[float], Field(min_length=2, max_length=10_000)]
    confidence: Annotated[float, Field(gt=0, lt=1)] = 0.95
    resamples: Annotated[int, Field(ge=100, le=20_000)] = 2000
    seed: int | None = None


class BootstrapResponse(BaseModel):
    mean: float
    lower: float
    upper: float
    confidence: float
    resamples: int

    @classmethod
    def from_domain(cls, ci: ConfidenceInterval) -> "BootstrapResponse":
        return cls(
            mean=ci.mean,
            lower=ci.lower,
            upper=ci.upper,
            confidence=ci.confidence,
            resamples=ci.resamples,
        )
