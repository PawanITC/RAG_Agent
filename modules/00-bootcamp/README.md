# Module 0 - Language & Tooling Bootcamp

One API contract, two production-shaped implementations. The theory is on the course website
(`site/module-00/`); this folder holds the code.

```
00-bootcamp/
  shared/                 single source of truth for both tracks
    openapi.yaml          the API contract (6 operations)
    features/*.feature    Gherkin scenarios run by pytest-bdd AND Cucumber
  python/                 FastAPI service (ports & adapters)  -> :8000
  java/                   Spring Boot 4 + Spring AI 2 service  -> :8080
  compose.yaml            runs both (plus optional Ollama for a real local model)
```

| Endpoint | Concept |
|---|---|
| `GET /health` | health checks / probes |
| `POST /chat`, `POST /chat/stream` | LLM chat through a vendor-neutral port; SSE streaming |
| `POST /chat/batch` | bounded concurrency, retries, exponential backoff with full jitter |
| `POST /vectors/similarity` | cosine, dot product, Euclidean distance |
| `POST /statistics/bootstrap-ci` | percentile bootstrap confidence intervals |

## Run

```bash
# Both services in Docker (fake LLM, no API key needed)
docker compose up --build --wait
curl -s localhost:8000/health && curl -s localhost:8080/health

# Python track
cd python && uv sync && uv run pytest            # 84 tests: unit, API, contract, BDD
uv run uvicorn bootcamp.main:create_app --factory --reload

# Java track
cd java && mvn verify                             # 72 tests: unit, API, contract, BDD
mvn spring-boot:run
```

## Cross-language acceptance tests

Each track's BDD suite can target any running service:

```bash
BOOTCAMP_BASE_URL=http://localhost:8080 uv run pytest tests/bdd           # Python suite -> Java service
BOOTCAMP_BASE_URL=http://localhost:8000 mvn test -Dtest=CucumberAcceptanceTest \
  -Dsurefire.failIfNoSpecifiedTests=false                                  # Java suite -> Python service
```

CI (`.github/workflows/module-00-bootcamp.yml`) runs all four combinations against the containers.

## Configuration (same variables for both tracks)

| Variable | Default | Meaning |
|---|---|---|
| `BOOTCAMP_LLM_PROVIDER` | `fake` | `fake` (deterministic, offline) or `openai` (any OpenAI-compatible API) |
| `BOOTCAMP_LLM_BASE_URL` | `http://localhost:11434/v1` | API root including `/v1` (Ollama default) |
| `BOOTCAMP_LLM_MODEL` | `llama3.2` | model name |
| `BOOTCAMP_LLM_API_KEY` | `not-set` | secret - put it in `.env`, never commit it |
| `BOOTCAMP_LLM_TIMEOUT_SECONDS` | `60` | provider timeout |
| `BOOTCAMP_BATCH_MAX_CONCURRENCY` | `4` | default in-flight limit for `/chat/batch` |
| `BOOTCAMP_RETRY_MAX_ATTEMPTS` | `3` | attempts per batch item |
| `BOOTCAMP_RETRY_BASE_DELAY_SECONDS` / `..._MAX_DELAY_SECONDS` | `0.05` / `2.0` | backoff bounds |
| `BOOTCAMP_LOG_LEVEL` | `INFO` | log level (JSON logs) |

Real local model: `docker compose --profile local-llm up -d`, then
`docker compose exec ollama ollama pull llama3.2`, and restart with `BOOTCAMP_LLM_PROVIDER=openai`.
