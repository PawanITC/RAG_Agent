import httpx2
from pytest_bdd import then


@then("the request is rejected as invalid")
def request_rejected(response: httpx2.Response) -> None:
    assert response.status_code == 422, response.text
    assert response.headers["content-type"].startswith("application/problem+json")
    assert response.json()["status"] == 422
