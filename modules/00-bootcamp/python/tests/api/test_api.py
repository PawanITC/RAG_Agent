"""API-level tests: HTTP status codes, problem details, headers, streaming."""

from collections.abc import AsyncIterator, Callable, Iterator

import pytest
from fastapi.testclient import TestClient

from bootcamp.core.config import Settings
from bootcamp.domain.errors import LlmError, TransientLlmError
from bootcamp.domain.models import ChatPrompt
from bootcamp.infrastructure.llm.fake import FakeLlmClient
from bootcamp.main import create_app
from tests.support.sse import parse_chat_stream


class ErroringLlm(FakeLlmClient):
    def __init__(self, error: Exception) -> None:
        super().__init__()
        self.error = error

    async def complete(self, prompt: ChatPrompt) -> str:
        raise self.error

    async def stream(self, prompt: ChatPrompt) -> AsyncIterator[str]:
        yield "partial "
        raise self.error


ClientFactory = Callable[[FakeLlmClient], TestClient]


@pytest.fixture
def make_client(settings: Settings) -> Iterator[ClientFactory]:
    clients: list[TestClient] = []

    def factory(llm: FakeLlmClient) -> TestClient:
        client = TestClient(create_app(settings, llm)).__enter__()
        clients.append(client)
        return client

    yield factory
    for client in clients:
        client.__exit__(None, None, None)


def assert_problem(response: object, status: int) -> dict[str, object]:
    assert response.status_code == status, response.text  # type: ignore[attr-defined]
    assert response.headers["content-type"].startswith("application/problem+json")  # type: ignore[attr-defined]
    body: dict[str, object] = response.json()  # type: ignore[attr-defined]
    assert body["status"] == status
    assert body["type"] == "about:blank"
    return body


def test_health(client: TestClient) -> None:
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json() == {"status": "UP"}


def test_request_id_is_generated_or_echoed(client: TestClient) -> None:
    generated = client.get("/health").headers["x-request-id"]
    assert len(generated) == 32
    assert (
        client.get("/health", headers={"X-Request-ID": "abc-123"}).headers["x-request-id"]
        == "abc-123"
    )
    unsafe = client.get("/health", headers={"X-Request-ID": "bad id\n"}).headers["x-request-id"]
    assert unsafe != "bad id\n"


def test_chat_returns_reply(client: TestClient) -> None:
    response = client.post("/chat", json={"message": "hi", "system": "be nice"})
    assert response.json() == {"reply": "Echo: hi", "provider": "fake", "model": "fake-echo"}


@pytest.mark.parametrize("body", [{"message": "   "}, {"message": ""}, {}, {"message": "x" * 8001}])
def test_invalid_chat_requests_return_problem_details(client: TestClient, body: object) -> None:
    problem = assert_problem(client.post("/chat", json=body), 422)
    assert problem["instance"] == "/chat"
    assert problem["errors"]


def test_malformed_json_is_rejected(client: TestClient) -> None:
    response = client.post(
        "/chat", content=b"{not json", headers={"content-type": "application/json"}
    )
    assert_problem(response, 422)


def test_stream_sends_deltas_then_done(client: TestClient) -> None:
    with client.stream("POST", "/chat/stream", json={"message": "a b"}) as response:
        assert response.headers["content-type"].startswith("text/event-stream")
        result = parse_chat_stream(response.iter_lines())
    assert result.deltas == ["Echo: ", "a ", "b"]
    assert result.done


def test_stream_reports_provider_errors_in_band(make_client: ClientFactory) -> None:
    client = make_client(ErroringLlm(LlmError("boom")))
    with client.stream("POST", "/chat/stream", json={"message": "x"}) as response:
        result = parse_chat_stream(response.iter_lines())
    assert result.deltas == ["partial "]
    assert result.error == "boom"
    assert not result.done


@pytest.mark.parametrize(
    ("error", "status"), [(TransientLlmError("slow"), 503), (LlmError("bad key"), 502)]
)
def test_provider_errors_map_to_gateway_statuses(
    make_client: ClientFactory, error: Exception, status: int
) -> None:
    client = make_client(ErroringLlm(error))
    assert_problem(client.post("/chat", json={"message": "x"}), status)


def test_batch_validation(client: TestClient) -> None:
    assert_problem(client.post("/chat/batch", json={"messages": []}), 422)
    assert_problem(client.post("/chat/batch", json={"messages": ["a"], "max_concurrency": 0}), 422)


def test_similarity_and_domain_validation(client: TestClient) -> None:
    ok = client.post("/vectors/similarity", json={"a": [1, 2, 3], "b": [4, 5, 6], "metric": "dot"})
    assert ok.json() == {"metric": "dot", "value": 32.0}
    default_metric = client.post("/vectors/similarity", json={"a": [1, 0], "b": [1, 0]})
    assert default_metric.json()["metric"] == "cosine"
    assert_problem(
        client.post("/vectors/similarity", json={"a": [1], "b": [1], "metric": "manhattan"}), 422
    )
    problem = assert_problem(client.post("/vectors/similarity", json={"a": [1], "b": [1, 2]}), 422)
    assert "same dimension" in str(problem["detail"])


def test_bootstrap_endpoint(client: TestClient) -> None:
    response = client.post(
        "/statistics/bootstrap-ci", json={"values": [1, 2, 3, 4], "seed": 1, "resamples": 500}
    )
    body = response.json()
    assert response.status_code == 200
    assert body["mean"] == 2.5
    assert body["lower"] <= 2.5 <= body["upper"]
    assert (body["confidence"], body["resamples"]) == (0.95, 500)
