import httpx2
from pytest_bdd import parsers, then, when


@when("I check the service health", target_fixture="response")
def check_health(api: httpx2.Client) -> httpx2.Response:
    return api.get("/health")


@then(parsers.parse('the service reports status "{status}"'))
def service_reports_status(response: httpx2.Response, status: str) -> None:
    assert response.status_code == 200, response.text
    assert response.json()["status"] == status


@then("the response carries a request id")
def response_has_request_id(response: httpx2.Response) -> None:
    assert response.headers.get("x-request-id")
