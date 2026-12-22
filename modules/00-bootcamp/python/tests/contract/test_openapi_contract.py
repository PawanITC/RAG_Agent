"""The FastAPI app must implement every operation in the shared OpenAPI contract."""

from typing import Any

import pytest
import yaml
from fastapi.testclient import TestClient

from tests.conftest import SHARED_DIR

HTTP_METHODS = {"get", "put", "post", "delete", "patch", "head", "options"}


def contract_operations() -> list[tuple[str, str, str]]:
    spec: dict[str, Any] = yaml.safe_load((SHARED_DIR / "openapi.yaml").read_text("utf-8"))
    return [
        (path, method, operation["operationId"])
        for path, operations in spec["paths"].items()
        for method, operation in operations.items()
        if method in HTTP_METHODS
    ]


@pytest.mark.parametrize(("path", "method", "operation_id"), contract_operations())
def test_operation_is_implemented(
    client: TestClient, path: str, method: str, operation_id: str
) -> None:
    implemented = client.app.openapi()["paths"]  # type: ignore[attr-defined]
    assert method in implemented.get(path, {}), f"{method.upper()} {path} is not implemented"
    assert implemented[path][method]["operationId"] == operation_id
