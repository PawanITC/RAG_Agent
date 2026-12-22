"""Domain exceptions. The API layer maps them to HTTP problem responses."""


class DomainError(Exception):
    """Base class for all errors raised by the domain layer."""


class DomainValidationError(DomainError):
    """The input is well-formed but violates a business rule (HTTP 422)."""


class LlmError(DomainError):
    """The LLM provider failed and retrying will not help (HTTP 502)."""


class TransientLlmError(LlmError):
    """The LLM provider failed temporarily (timeout, rate limit, 5xx); retrying may help."""


class RetryExhaustedError(LlmError):
    """A transient failure persisted after every allowed attempt (HTTP 503)."""

    def __init__(self, attempts: int, cause: Exception) -> None:
        super().__init__(f"gave up after {attempts} attempts: {cause}")
        self.attempts = attempts
