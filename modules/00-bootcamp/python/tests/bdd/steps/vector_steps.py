import httpx2
import pytest
from pytest_bdd import parsers, then, when


def parse_vector(text: str) -> list[float]:
    return [float(x) for x in text.split(",")]


@when(
    parsers.parse('I compare vectors "{a}" and "{b}" using "{metric}"'), target_fixture="response"
)
def compare_vectors(api: httpx2.Client, a: str, b: str, metric: str) -> httpx2.Response:
    return api.post(
        "/vectors/similarity",
        json={"a": parse_vector(a), "b": parse_vector(b), "metric": metric},
    )


@then(parsers.parse("the similarity value is approximately {value}"))
def similarity_is(response: httpx2.Response, value: str) -> None:
    assert response.status_code == 200, response.text
    assert response.json()["value"] == pytest.approx(float(value), abs=1e-9)
