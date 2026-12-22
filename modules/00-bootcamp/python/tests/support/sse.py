"""Minimal Server-Sent Events parser for tests (accepts ``data:`` with or without a space)."""

import json
from collections.abc import Iterable
from dataclasses import dataclass, field


@dataclass
class SseResult:
    deltas: list[str] = field(default_factory=list)
    done: bool = False
    error: str | None = None


def _field(line: str, name: str) -> str | None:
    prefix = f"{name}:"
    if not line.startswith(prefix):
        return None
    return line.removeprefix(prefix).removeprefix(" ")


def parse_chat_stream(lines: Iterable[str]) -> SseResult:
    result = SseResult()
    event, data = "message", ""
    for line in lines:
        if line == "":
            if data:
                payload = json.loads(data)
                if event == "message":
                    result.deltas.append(payload["delta"])
                elif event == "done":
                    result.done = True
                elif event == "error":
                    result.error = payload["detail"]
            event, data = "message", ""
            continue
        if (value := _field(line, "event")) is not None:
            event = value
        elif (value := _field(line, "data")) is not None:
            data += value
    return result
