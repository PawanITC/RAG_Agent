# Project rules — RAG & AI Agents course

This repository is a graduate-level course on RAG and AI agents taught in **both Python and Java**.
`COURSE_OUTLINE.md` is the source of truth for the curriculum.

## Engineering rules for all code (outline, labs, examples, capstone)

- **Dockerized from day one.** Every piece of Python or Java code is a containerized service that
  can be built, started, tested, and deployed from the first commit. No notebook-only or
  "works on my machine" code.
- **Python services use FastAPI** (+ uvicorn, Pydantic, pydantic-settings).
- **Java services use Spring Boot 4 + Spring AI 2** (`ChatClient`, `EmbeddingModel`, `VectorStore`,
  advisors, tool calling, Spring AI MCP). LangChain4j or other Java frameworks appear only as
  optional comparisons.
- Each lab has one shared OpenAPI contract (`shared/openapi.yaml`) implemented by both tracks.
- Each lab folder (`modules/NN-name/`) has `shared/`, `python/` (with Dockerfile), `java/`
  (with Dockerfile), and a `compose.yaml`; `docker compose up` must start everything.
- Images: multi-stage builds, pinned dependencies, non-root user, health check, no secrets baked in.
- Tests at every level: unit, API (FastAPI `TestClient` / Spring MockMvc or WebTestClient),
  integration with Testcontainers, shared acceptance tests against the running containers,
  evaluation thresholds, and a container smoke test. Unit/API tests use a fake LLM; live-LLM
  tests are tagged and run separately.
- CI (GitHub Actions) from day one: lint → test → build image → integration/acceptance tests →
  eval gate → push image → deploy.
- When the outline changes, keep both tracks in parity: every new step, exercise, or lab must
  have a Python (FastAPI) and a Java (Spring Boot + Spring AI) version.

## Module layout and content rules

- **All explanations/theory are static HTML pages** in `site/` (deployable to Netlify via
  `netlify.toml`, AWS S3 + CloudFront via `infra/aws/`, or AWS Amplify via `amplify.yml`).
  One folder per module (`site/module-NN/`), reusing `site/assets/css/style.css`,
  `site/assets/js/main.js`, the topbar/track toggle, sidebar and pager of
  `site/module-00/index.html`. Show code for both languages with the `.code-tabs` markup.
  Every page must pass `python tools/check_site.py site`.
- **Code lives in separate per-language folders**: `modules/NN-name/python/` and
  `modules/NN-name/java/`, with `modules/NN-name/shared/` for the OpenAPI contract and
  Gherkin features. Use enterprise structure (ports and adapters): `domain` (no framework
  imports), `infrastructure` (adapters), `api` (HTTP), config / composition root.
- **BDD is mandatory**: behaviour is specified once in `shared/features/*.feature` and run by
  pytest-bdd (Python) and Cucumber JVM (Java); both suites must also pass against the other
  language's running container (`BOOTCAMP_BASE_URL`).
- Explanations must be backed by theory (the why, with formulas where relevant) and code shown
  on the site must match the real files in `modules/` (added explanatory comments excepted).
- **Every code block or snippet on the site carries inline comments in plain, layman's terms**
  explaining what the code does and why — written for a reader who is new to the language.
  Comment the important lines (aim for roughly one comment per logical step, not per token),
  using the language's own comment syntax inside `<span class="c">…</span>`. For formats with
  no comment syntax (JSON, HTTP bodies, command output) use `<span class="c note">…</span>`
  annotations, which the Copy button strips so copied text stays valid.
- Verify before claiming done: Python `uv run ruff check . && uv run mypy && uv run pytest`;
  Java `mvn verify`; `docker compose up --build --wait` plus cross-language BDD runs.
