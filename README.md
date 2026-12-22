# RAG & AI Agents — Research-Scientist-Level Course

A graduate-level curriculum on **Retrieval-Augmented Generation (RAG)** and **AI Agents**,
covering foundations (LLMs, embeddings, information retrieval, vector search), advanced RAG,
agent architectures (tool use, planning, memory, multi-agent, RL), and rigorous evaluation,
safety, and production practice.

Every module is taught in **both Python and Java**: each lab has a shared specification, a
step-by-step tutorial for each language, and Python, Java, and cross-language exercises.

## Contents

- [`COURSE_OUTLINE.md`](COURSE_OUTLINE.md) — full course outline: a language bootcamp plus
  22 modules in 4 parts, readings, two-language labs and exercises, capstone, grading, and a
  16-week schedule.

## Planned repository layout

As the course grows, material will be added per module:

```
modules/
  00-bootcamp/
  01-llm-foundations/
    notes.md
    slides/
    shared/      # spec, datasets, acceptance tests, golden files
    python/      # pyproject.toml, src/, tests/, notebooks/
    java/        # pom.xml or build.gradle, src/main/java, src/test/java
  02-embeddings/
  ...
capstone/
resources/
docker-compose.yml   # shared services for both tracks
```
