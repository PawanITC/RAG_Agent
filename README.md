# RAG & AI Agents — Research-Scientist-Level Course

A graduate-level curriculum on **Retrieval-Augmented Generation (RAG)** and **AI Agents**,
covering foundations (LLMs, embeddings, information retrieval, vector search), advanced RAG,
agent architectures (tool use, planning, memory, multi-agent, RL), and rigorous evaluation,
safety, and production practice.

Every module is taught in **both Python and Java**: each lab has a shared specification, a
step-by-step tutorial for each language, and Python, Java, and cross-language exercises.

All code is **Dockerized, deployable, and testable from day one**: Python services use
**FastAPI**, Java services use **Spring Boot + Spring AI**, and both tracks implement the same
OpenAPI contract per lab and run with `docker compose up`.

## Contents

- [`COURSE_OUTLINE.md`](COURSE_OUTLINE.md) — full course outline: a language bootcamp plus
  22 modules in 4 parts, readings, two-language labs and exercises, capstone, grading, and a
  16-week schedule.

- [`site/`](site/) — the course website: all explanations and theory as static HTML, with
  Python/Java code tabs. Check with `python tools/check_site.py site`, then deploy with
  Netlify (`netlify.toml`), AWS Amplify (`amplify.yml`), or AWS S3 + CloudFront
  (`infra/aws/static-site.yaml` + `infra/aws/deploy-site.sh`).
- [`modules/00-bootcamp/`](modules/00-bootcamp/) — Module 0 code: shared OpenAPI contract and
  Gherkin features, a FastAPI service (`python/`) and a Spring Boot + Spring AI service
  (`java/`), both hexagonal and BDD-tested, run together with `docker compose up`.

## Repository layout

```
site/                  static course website (one folder per module)
  assets/              shared CSS/JS (track toggle, code tabs)
  module-00/           Module 0 chapters
modules/
  00-bootcamp/
    shared/            openapi.yaml + features/*.feature (BDD, run by both tracks)
    python/            FastAPI: src/bootcamp/{domain,infrastructure,api}, tests/, Dockerfile
    java/              Spring Boot: src/main/java/.../{domain,infrastructure,api,config}, Dockerfile
    compose.yaml       runs both services (+ optional Ollama)
  01-llm-foundations/  (same layout, coming next)
infra/aws/             CloudFormation for S3 + CloudFront hosting
tools/check_site.py    HTML structure and link checker
.github/workflows/     CI: per-module test/build/acceptance/publish, site check
```
