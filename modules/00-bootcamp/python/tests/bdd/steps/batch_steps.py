import httpx2
from pytest_bdd import parsers, then, when


@when(
    parsers.parse("I send a batch of chat messages with concurrency {concurrency:d}:"),
    target_fixture="response",
)
def send_batch(api: httpx2.Client, concurrency: int, datatable: list[list[str]]) -> httpx2.Response:
    messages = [row[0] for row in datatable[1:]]
    return api.post("/chat/batch", json={"messages": messages, "max_concurrency": concurrency})


@then("the batch results are:")
def batch_results_are(response: httpx2.Response, datatable: list[list[str]]) -> None:
    assert response.status_code == 200, response.text
    header, *rows = datatable
    expected = [dict(zip(header, row, strict=True)) for row in rows]
    actual = response.json()["results"]
    assert len(actual) == len(expected)
    for want, got in zip(expected, actual, strict=True):
        assert got["index"] == int(want["index"])
        assert got["status"] == want["status"]
        assert (got["reply"] or "") == want["reply"]
        assert got["attempts"] == int(want["attempts"])
