"""Module 0 bootcamp service - Python track (FastAPI).

Package layout follows a ports-and-adapters (hexagonal) architecture:

- ``domain``          pure business logic: models, ports (interfaces), services. No HTTP.
- ``infrastructure``  adapters that implement the ports (fake LLM, OpenAI-compatible HTTP LLM).
- ``api``             the HTTP adapter: FastAPI routers, request/response schemas, error mapping.
- ``core``            cross-cutting concerns: configuration and logging.
- ``container``       the composition root that wires everything together.
"""

__version__ = "0.1.0"
