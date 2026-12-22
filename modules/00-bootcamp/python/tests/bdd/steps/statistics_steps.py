import json

import httpx2
import pytest
from pytest_bdd import parsers, then, when


@when(
    parsers.parse('I request a {confidence:d}% bootstrap confidence interval for "{values}"'),
    target_fixture="response",
)
def request_interval(api: httpx2.Client, confidence: int, values: str) -> httpx2.Response:
    payload = {
        "values": [float(v) for v in values.split(",")],
        "confidence": confidence / 100,
        "resamples": 2000,
        "seed": 7,
    }
    return api.post("/statistics/bootstrap-ci", json=payload)


def interval(response: httpx2.Response) -> dict[str, float]:
    assert response.status_code == 200, response.text
    body: dict[str, float] = response.json()
    return body


@then(parsers.parse("the reported mean is approximately {mean}"))
def mean_is(response: httpx2.Response, mean: str) -> None:
    assert interval(response)["mean"] == pytest.approx(float(mean), abs=1e-9)


@then("the interval contains the mean")
def interval_contains_mean(response: httpx2.Response) -> None:
    ci = interval(response)
    assert ci["lower"] <= ci["mean"] <= ci["upper"]


@then("the interval lies within the range of the data")
def interval_within_range(response: httpx2.Response) -> None:
    values = json.loads(response.request.content)["values"]
    ci = interval(response)
    assert min(values) <= ci["lower"] <= ci["upper"] <= max(values)


@then(parsers.parse("the interval bounds are both {bound}"))
def bounds_are(response: httpx2.Response, bound: str) -> None:
    ci = interval(response)
    assert ci["lower"] == pytest.approx(float(bound), abs=1e-12)
    assert ci["upper"] == pytest.approx(float(bound), abs=1e-12)
