import httpx2
from pytest_bdd import parsers, then, when

from tests.support.sse import SseResult, parse_chat_stream


@when(parsers.parse('I send the chat message "{message}"'), target_fixture="response")
def send_chat_message(api: httpx2.Client, message: str) -> httpx2.Response:
    return api.post("/chat", json={"message": message})


@when("I send an empty chat message", target_fixture="response")
def send_empty_chat_message(api: httpx2.Client) -> httpx2.Response:
    return api.post("/chat", json={"message": ""})


@then(parsers.parse('the reply is "{reply}"'))
def reply_is(response: httpx2.Response, reply: str) -> None:
    assert response.status_code == 200, response.text
    assert response.json()["reply"] == reply


@then(parsers.parse('the reply comes from provider "{provider}"'))
def reply_comes_from(response: httpx2.Response, provider: str) -> None:
    assert response.json()["provider"] == provider


@when(parsers.parse('I stream the chat message "{message}"'), target_fixture="stream")
def stream_chat_message(api: httpx2.Client, message: str) -> SseResult:
    with api.stream("POST", "/chat/stream", json={"message": message}) as response:
        assert response.status_code == 200
        assert response.headers["content-type"].startswith("text/event-stream")
        result = parse_chat_stream(response.iter_lines())
    assert result.done, f"stream did not finish cleanly (error={result.error!r})"
    return result


@then(parsers.parse("I receive more than {count:d} chunk"))
def receive_more_than(stream: SseResult, count: int) -> None:
    assert len(stream.deltas) > count


@then(parsers.parse('the chunks join to "{text}"'))
def chunks_join_to(stream: SseResult, text: str) -> None:
    assert "".join(stream.deltas) == text
