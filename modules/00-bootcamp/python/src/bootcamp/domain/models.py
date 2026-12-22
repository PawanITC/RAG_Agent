"""Immutable domain value objects."""

from dataclasses import dataclass
from enum import StrEnum


@dataclass(frozen=True, slots=True)
class ChatPrompt:
    message: str
    system: str | None = None


@dataclass(frozen=True, slots=True)
class ChatReply:
    reply: str
    provider: str
    model: str


class BatchStatus(StrEnum):
    OK = "ok"
    FAILED = "failed"


@dataclass(frozen=True, slots=True)
class BatchItemResult:
    index: int
    status: BatchStatus
    reply: str | None
    attempts: int
    error: str | None


class SimilarityMetric(StrEnum):
    COSINE = "cosine"
    DOT = "dot"
    EUCLIDEAN = "euclidean"


@dataclass(frozen=True, slots=True)
class ConfidenceInterval:
    mean: float
    lower: float
    upper: float
    confidence: float
    resamples: int
