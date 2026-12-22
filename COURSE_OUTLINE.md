# Retrieval-Augmented Generation & AI Agents
## A Graduate / Research-Scientist-Level Course

> **Course code (suggested):** CS-7xx · **Level:** Advanced graduate / professional research
> **Duration:** 16 weeks (≈ 3 h lecture + 3 h lab per week) · **Format:** Lectures, paper seminars, labs, research project
> **Languages:** Every concept is taught and implemented in **both Python and Java**
> **Engineering stack:** Python → **FastAPI** · Java → **Spring Boot + Spring AI** · every lab is **Dockerized, deployable, and tested from day one**

---

## Table of Contents

1. [Course Overview](#1-course-overview)
2. [Prerequisites](#2-prerequisites)
3. [Learning Outcomes](#3-learning-outcomes)
4. [Course Structure at a Glance](#4-course-structure-at-a-glance)
5. [Dual-Language Approach: Python & Java](#5-dual-language-approach-python--java)
6. [Engineering Standard: Dockerized, Deployable, Testable from Day One](#6-engineering-standard-dockerized-deployable-testable-from-day-one)
7. [Module 0 — Language & Tooling Bootcamp](#module-0--language--tooling-bootcamp)
8. [Part I — Foundations](#part-i--foundations)
9. [Part II — Retrieval-Augmented Generation](#part-ii--retrieval-augmented-generation)
10. [Part III — AI Agents](#part-iii--ai-agents)
11. [Part IV — Rigor, Safety & Production](#part-iv--rigor-safety--production)
12. [Capstone Research Project](#capstone-research-project)
13. [Assessment & Grading](#assessment--grading)
14. [16-Week Schedule](#16-week-schedule)
15. [Core Textbooks & Reference Material](#core-textbooks--reference-material)
16. [Lab Environment & Tooling](#lab-environment--tooling)
17. [Course Policies](#course-policies)

---

## 1. Course Overview

Large language models (LLMs) are powerful but limited: their knowledge is frozen at training
time, they hallucinate, they cannot act on the world, and their reasoning is bounded by a single
forward pass over a finite context. Two research programs address these limits:

- **Retrieval-Augmented Generation (RAG)** — conditioning generation on evidence retrieved from
  external, updatable, attributable knowledge sources.
- **AI Agents** — systems in which a model acts as a *policy* that perceives, plans, uses tools,
  maintains memory, and takes multi-step actions in an environment toward a goal.

This course treats both as **scientific disciplines**, not just engineering recipes. Students
will learn the theory (information retrieval, representation learning, sequential decision
making), read and critique the primary literature, reproduce key results, design rigorous
evaluations, and conduct an original research project of publishable quality.

**Guiding philosophy**

1. *First principles before frameworks* — every abstraction is built from scratch before a library is used.
2. *Measure everything* — no claim without an evaluation, a baseline, an ablation, and error bars.
3. *Read the papers* — each module is anchored in seminal and state-of-the-art publications.
4. *Systems thinking* — latency, cost, reliability, and safety are first-class research concerns.
5. *Two ecosystems, one science* — every algorithm is implemented in Python (the research
   ecosystem) and Java (the enterprise ecosystem), so students understand the concept
   independently of any one language or library.
6. *Ship from day one* — every piece of code, in both languages, is a Dockerized service
   (FastAPI or Spring Boot) with automated tests and a deploy pipeline from the first week.

---

## 2. Prerequisites

| Area | Expected level |
|---|---|
| Programming — Python | Fluent Python; comfortable with async code, type hints, testing, virtual environments |
| Programming — Java | Working knowledge of Java 17+ (classes, interfaces, generics, collections, streams, exceptions) and Maven or Gradle; Java 21 features are taught in Module 0 |
| Tools | Git, command line, Docker basics, REST/JSON |
| Machine learning | Supervised learning, loss functions, optimization (SGD/Adam), overfitting, regularization |
| Deep learning | PyTorch; MLPs, backprop, attention basics |
| Mathematics | Linear algebra (vector spaces, SVD, norms), probability & statistics (Bayes, MLE, hypothesis tests), basic information theory |
| NLP (recommended) | Tokenization, language modeling, sequence-to-sequence models |

**Module 0 (Week 0):** Math and statistics refresher plus a two-track language and tooling
bootcamp; see [Module 0](#module-0--language--tooling-bootcamp).

---

## 3. Learning Outcomes

By the end of this course, students will be able to:

1. **Explain** the mathematical foundations of transformers, dense/sparse retrieval, approximate
   nearest-neighbor search, and sequential decision making as they apply to LLM systems.
2. **Implement** a complete RAG stack from scratch — ingestion, chunking, indexing, hybrid
   retrieval, reranking, grounded generation, and citation.
3. **Design** advanced RAG architectures (adaptive, corrective, graph-based, multimodal) and
   justify architectural choices with evidence.
4. **Build** LLM agents with tool use, planning, memory, and multi-agent coordination, and
   reason formally about their failure modes.
5. **Train** components — fine-tune retrievers and rerankers, and apply RL / preference
   optimization to agent policies.
6. **Evaluate** RAG and agent systems rigorously: construct benchmarks, use LLM-as-judge
   responsibly, quantify uncertainty, and detect contamination.
7. **Secure** agentic systems against prompt injection, data exfiltration, and unsafe actions.
8. **Deploy** systems with observability, cost/latency budgets, and continuous evaluation.
9. **Conduct** original research: formulate hypotheses, run controlled experiments, and write a
   conference-style paper.
10. **Implement and port** every core component in both Python and Java, choose the right
    ecosystem for research vs production, and build systems where Python and Java components
    interoperate (MCP, A2A, REST/gRPC, ONNX).

---

## 4. Course Structure at a Glance

| Part | Modules | Theme |
|---|---|---|
| **I. Foundations** | 1 – 4 | LLMs, embeddings, information retrieval, vector search |
| **II. RAG** | 5 – 10 | Pipelines, ingestion, advanced retrieval, architectures, evaluation, training |
| **III. Agents** | 11 – 18 | Agent theory, tool use, reasoning/planning, memory, agentic RAG, multi-agent, computer-use, RL for agents |
| **IV. Rigor, Safety & Production** | 19 – 22 | Agent evaluation, security & alignment, LLMOps, research methodology |
| **Capstone** | — | Original research project + paper + defense |

Each module contains: **Learning objectives · Topics · Key readings · Lab (shared spec + Python
track + Java track) · Exercises (Python, Java, cross-language) · Discussion questions**.

---

## 5. Dual-Language Approach: Python & Java

### Why both languages?

| | Python | Java |
|---|---|---|
| Role in the field | The research language: model training, experiments, most papers and reference code | The enterprise language: large production backends, search infrastructure (Lucene, Elasticsearch, OpenSearch, Solr), regulated industries |
| Strengths for this course | PyTorch, Hugging Face, notebooks, fast prototyping, evaluation libraries | Strong typing, concurrency (virtual threads), JVM performance, mature ops tooling, Lucene's built-in BM25 and HNSW |
| What students learn | How to *discover* and *measure* | How to *engineer* and *operate* at scale |

### How every lab is structured

1. **Shared specification:** a language-neutral problem statement, dataset, input/output
   schemas (JSONL), and acceptance tests.
2. **Step-by-step tutorial table:** each step shows the Python implementation path and the Java
   implementation path side by side.
3. **From scratch first, libraries second:** in both languages, students build the core
   algorithm by hand before using a library or framework.
4. **Exercises:** Python-specific, Java-specific, and a **cross-language exercise** (a parity
   test, a benchmark comparison, or interoperability between the two).
5. **Shared evaluation:** both tracks write results in the same formats (TREC run files, JSONL
   predictions, CSV metrics), so one evaluation harness grades both, and each track can be
   evaluated against the other.

### Parity rules

- **Functional parity:** both implementations pass the same acceptance tests.
- **Numerical parity:** where deterministic (tokenization, BM25 scores, embeddings from the same
  ONNX model), outputs must match within a stated tolerance. "Golden files" are provided.
- **Honest asymmetry:** model *training* (Modules 1, 2, 10, 18) is far more mature in Python.
  In those modules the Java track trains small models with DJL where practical, and otherwise
  focuses on what Java teams do in industry: data pipelines, serving exported models (ONNX /
  DJL), environments, and reward services that a Python trainer consumes.

### Ecosystem map

| Concern | Python | Java |
|---|---|---|
| Build & environment | uv / pip / Poetry, venv | Maven or Gradle, JDK 21+ (LTS) |
| Numerics | NumPy, PyTorch | Plain arrays + Vector API (incubator), DJL NDArray, ND4J |
| Model inference | PyTorch, Hugging Face Transformers, ONNX Runtime | DJL (Deep Java Library), ONNX Runtime Java, DJL Hugging Face tokenizers |
| Tokenizers | tokenizers, tiktoken, SentencePiece | DJL HuggingFace tokenizers, JTokkit |
| Training | PyTorch, sentence-transformers, PEFT, TRL | DJL training API (small models); otherwise Python-trained → ONNX export |
| Classic ML / stats | scikit-learn, SciPy, statsmodels | Smile, Tribuo, Apache Commons Math |
| Lexical search | rank_bm25, Pyserini, Elasticsearch/OpenSearch clients | Apache Lucene, Anserini, Elasticsearch/OpenSearch Java clients |
| Vector search | FAISS, hnswlib | Lucene HNSW (KnnFloatVectorField), JVector |
| Vector databases | Qdrant, Weaviate, Milvus, pgvector clients | Qdrant, Weaviate, Milvus Java clients; pgvector via JDBC |
| Document parsing | PyMuPDF, pdfplumber, unstructured, Docling | Apache Tika, Apache PDFBox, Tabula-java, Tess4J (OCR) |
| LLM APIs | Official vendor Python SDKs, httpx2 (httpx successor) | **Spring AI** `ChatClient` (default); `java.net.http.HttpClient` + Jackson for from-scratch steps |
| Structured output / schemas | Pydantic | Records + Jackson + JSON-Schema generators (e.g., victools) |
| LLM / RAG frameworks | LlamaIndex, LangChain, DSPy, Haystack (used inside the FastAPI app) | **Spring AI** (default: `ChatClient`, `EmbeddingModel`, `VectorStore`, advisors, modular RAG); LangChain4j as an optional comparison |
| Agent frameworks | LangGraph, AutoGen, vendor agent SDKs | **Spring AI** (tool calling, chat memory, advisors, MCP); LangChain4j agentic workflows and Google ADK for Java as optional comparisons |
| MCP | MCP Python SDK (mounted in the FastAPI app) | **Spring AI MCP** server/client starters (built on the MCP Java SDK) |
| Concurrency | asyncio | Virtual threads, CompletableFuture, structured concurrency (preview) |
| Graphs | networkx, igraph, graspologic | JGraphT, Neo4j Java driver (+ Graph Data Science) |
| Testing | pytest, FastAPI `TestClient` / httpx2, hypothesis, Testcontainers for Python | JUnit 5, Spring Boot Test (`@SpringBootTest`, MockMvc / WebTestClient), AssertJ, Testcontainers |
| Benchmarking | timeit, pytest-benchmark, Locust | JMH, Gatling |
| Web services (**course standard**) | **FastAPI** + uvicorn | **Spring Boot 4** (+ **Spring AI 2**) |
| Containers | Multi-stage Dockerfile (python-slim + uv), Docker Compose | Multi-stage Dockerfile (Eclipse Temurin) or Spring Boot buildpacks, Docker Compose |
| Observability | OpenTelemetry Python, Prometheus client | OpenTelemetry Java agent, Micrometer |
| Resilience / durability | tenacity, Temporal Python SDK | Resilience4j, Temporal Java SDK |
| Notebooks & plots | Jupyter, matplotlib | JShell, Jupyter Java kernel (IJava), XChart, or CSV export to a shared plotting notebook |

---

## 6. Engineering Standard: Dockerized, Deployable, Testable from Day One

Every piece of code in this course, in Python or Java, lab or capstone, is a **containerized
service that can be deployed and tested from the first day**. Notebook-only or "works on my
machine" submissions are not accepted. Notebooks may be used for exploration and plotting, but
the code they call must live in the service package.

### Standard stack

| | Python track | Java track |
|---|---|---|
| Service framework | **FastAPI** + uvicorn | **Spring Boot 4** |
| LLM / RAG / agent layer | Vendor SDKs and from-scratch code; Python frameworks (LlamaIndex, LangGraph, DSPy) inside the FastAPI app | **Spring AI** (`ChatClient`, `EmbeddingModel`, `VectorStore`, advisors, tool calling, MCP); from-scratch algorithms as Spring beans |
| API contract | Each lab has one shared OpenAPI spec (`shared/openapi.yaml`); both tracks implement the same endpoints and JSON schemas | Same spec |
| Configuration | Environment variables via `pydantic-settings` | `application.yml` + environment variables (`@ConfigurationProperties`) |
| Health & readiness | `GET /health` | Spring Boot Actuator health, mapped to `/health` |
| Container image | Multi-stage Dockerfile (python-slim + uv), non-root user | Multi-stage Dockerfile (Temurin JDK build → JRE runtime) or Cloud Native Buildpacks, non-root user |
| Local deployment | `docker compose up` starts the service and its dependencies | Same `compose.yaml` |
| Heavy jobs | Training, bulk indexing, and benchmarks run as one-off containers (`docker compose run …`); GPU via NVIDIA Container Toolkit | Same |

### Standard lab layout

```
modules/NN-name/
  shared/        openapi.yaml, datasets/, acceptance-tests/, golden/
  python/        pyproject.toml, uv.lock, app/ (FastAPI), tests/, Dockerfile
  java/          pom.xml or build.gradle, src/main/java, src/test/java, Dockerfile
  compose.yaml   Python service + Java service + dependencies
```

### Required tests for every lab

| Level | Python track | Java track |
|---|---|---|
| Unit | pytest | JUnit 5 + AssertJ |
| API | FastAPI `TestClient` | `@WebMvcTest` / MockMvc, or `@SpringBootTest` + WebTestClient |
| Integration (real dependencies) | Testcontainers for Python (pgvector, Qdrant, Redis, OpenSearch, …) | Testcontainers with Spring Boot `@ServiceConnection` |
| Contract / acceptance | Shared acceptance tests call the running container over HTTP | The same tests against the Java container |
| Evaluation | Lab metric thresholds as tests (e.g., nDCG@10 ≥ baseline) | Same thresholds |
| Smoke | Start the image; call `/health` and one real endpoint | Same |

**Deterministic LLM tests:** unit and API tests use a fake LLM with recorded responses (FastAPI
dependency override in Python; a mocked Spring AI `ChatModel` bean in Java). Tests that call a
live LLM are tagged (pytest marker / JUnit `@Tag`) and run separately, because they cost money
and are nondeterministic.

### CI/CD pipeline (from Week 0)

`lint → unit & API tests → build image → integration tests (Testcontainers) → start container
and run shared acceptance tests → evaluation gate → push image to registry → deploy (main branch)`

### Definition of Done for every lab

- [ ] `docker compose up` starts the Python and Java services with no manual steps
- [ ] Both services implement the lab's shared OpenAPI contract
- [ ] All test levels pass in CI, and the shared acceptance tests pass against both containers
- [ ] Images build from pinned dependencies, run as non-root, and contain no secrets (use environment variables or a secret store)
- [ ] The service is deployed: Docker Compose at minimum; a cloud container platform or Kubernetes for Labs 5, 12, 15, and 21
- [ ] The README explains how to run, test, and deploy

---

## Module 0 — Language & Tooling Bootcamp

**Objectives:** Bring every student to a working level in both languages, set up the shared
lab environment, and ship a first containerized, tested, deployed service in each stack:
FastAPI for Python and Spring Boot + Spring AI for Java.

**Topics (shared):** linear algebra for embeddings, probability for IR, statistics for
experiments (confidence intervals, bootstrap, paired tests), Git workflow, Docker, JSONL and
TREC formats.

| Step | Python track | Java track |
|---|---|---|
| 1. Environment | Install Python 3.11+, uv, Docker; create a project with `pyproject.toml` | Install JDK 21+ LTS, Docker; create a Spring Boot 4 project (Maven or Gradle) |
| 2. Language essentials | Type hints, dataclasses, Pydantic models, comprehensions, generators | Records, sealed interfaces, pattern matching for `switch`, `var`, streams, `Optional` |
| 3. Concurrency | `asyncio`, `async`/`await`, `gather`, semaphores for rate limits | Virtual threads, `ExecutorService`, `CompletableFuture`, semaphores |
| 4. HTTP & JSON | `httpx2` async client; JSON with Pydantic | `java.net.http.HttpClient`; Jackson `ObjectMapper` with records |
| 5. Numerics | NumPy vectors, matrix multiply, cosine similarity | `float[]` loops, then the Vector API (`jdk.incubator.vector`) for SIMD |
| 6. Testing | pytest, fixtures, parametrized tests, golden-file tests | JUnit 5, `@ParameterizedTest`, AssertJ, golden-file tests |
| 7. First LLM call | Call an LLM API with the vendor Python SDK; stream tokens | Call the same API with Spring AI `ChatClient` (and once with raw `HttpClient` to see what Spring AI does for you); stream tokens |
| 8. Tensor basics | PyTorch tensors, autograd | DJL NDArray; load and run an ONNX model with ONNX Runtime Java |
| 9. Service skeleton | FastAPI app with `GET /health` and `POST /chat`; Pydantic request/response models; settings from environment variables | Spring Boot app from Spring Initializr (Web, Actuator, Validation, Spring AI): `/health` and `POST /chat` via `ChatClient`; config in `application.yml` + environment variables |
| 10. Tests | Unit tests and API tests with `TestClient`; fake LLM via dependency override | Unit tests and `@SpringBootTest` / MockMvc tests; mocked `ChatModel` bean |
| 11. Dockerize | Multi-stage Dockerfile, non-root user, `HEALTHCHECK` | Multi-stage Dockerfile or `spring-boot:build-image`; non-root user |
| 12. Compose | `compose.yaml` with the service and shared dependencies; `docker compose up` | The same `compose.yaml` adds the Java service |
| 13. CI | GitHub Actions: lint → test → build image → start container → smoke-test `/health` and `/chat` | Same pipeline with Maven/Gradle |
| 14. Deploy | Deploy the image to a cloud container platform (or a local Kubernetes cluster such as kind) | Same |

**Service contract (both tracks, in `shared/openapi.yaml`):** `GET /health`, `POST /chat` (streaming and non-streaming). **Week 0 deliverable:** both services running via `docker compose up`, tests green in CI, deployed once.

**Exercises**
- *Python:* Write an async client that sends 100 prompts with a concurrency limit and retries.
- *Java:* Write the same client with virtual threads and a `Semaphore`; compare code size and throughput.
- *Cross-language:* Both clients read `prompts.jsonl` and write `responses.jsonl` in the shared schema; one validation script checks both.

---

# Part I — Foundations

## Module 1 — Large Language Models: The Engine

**Objectives:** Understand what an LLM computes, how it is trained, and why it fails in ways that motivate RAG and agents.

**Topics**
- 1.1 Language modeling as next-token prediction; perplexity and cross-entropy
- 1.2 Tokenization: BPE, WordPiece, SentencePiece/Unigram; effects on multilingual and code text
- 1.3 Transformer architecture: self-attention, multi-head attention, positional encodings (sinusoidal, RoPE, ALiBi), layer norm, residual streams
- 1.4 Efficient attention and long context: KV cache, FlashAttention, sliding-window & sparse attention, context-extension methods
- 1.5 Pretraining at scale: data mixtures, deduplication, scaling laws (Kaplan; Chinchilla)
- 1.6 Post-training: supervised instruction tuning, RLHF (reward models + PPO), DPO and other preference-optimization methods, constitutional / AI-feedback approaches
- 1.7 Decoding: greedy, beam, temperature, top-k, nucleus; constrained & structured decoding
- 1.8 Failure modes: hallucination taxonomy (intrinsic vs extrinsic), knowledge cutoff, calibration, sycophancy, positional bias
- 1.9 In-context learning: theories and empirical properties; prompt sensitivity
- 1.10 Reasoning models and test-time compute (overview; revisited in Module 13)

**Key readings**
- Vaswani et al., 2017 — *Attention Is All You Need*
- Kaplan et al., 2020 — *Scaling Laws for Neural Language Models*; Hoffmann et al., 2022 — *Training Compute-Optimal LLMs (Chinchilla)*
- Ouyang et al., 2022 — *Training language models to follow instructions with human feedback*
- Rafailov et al., 2023 — *Direct Preference Optimization*
- Ji et al., 2023 — *Survey of Hallucination in Natural Language Generation*

**Lab 1 — Mini-GPT from Scratch** · *Shared assets:* small text corpus, golden tokenization file, factual probe set

| Step | Python track | Java track |
|---|---|---|
| 1. BPE tokenizer | Implement BPE training and encoding in pure Python; compare with `tokenizers` / `tiktoken` | Implement BPE in plain Java (merge table as `Map<Pair, Integer>`); compare with DJL HuggingFace tokenizers / JTokkit |
| 2. Attention | Scaled dot-product and multi-head attention in PyTorch | Scaled dot-product attention with `float[][]`, then with DJL `NDArray` |
| 3. Model & training | Train a character- or BPE-level GPT in PyTorch; log loss and perplexity | Build the same small model with DJL (PyTorch engine) and train for a few epochs |
| 4. Decoding | Greedy, temperature, top-k, nucleus sampling over logits | The same four strategies in Java over a `float[]` logit vector |
| 5. Pretrained model | Run GPT-2 with Hugging Face Transformers | Run an ONNX-exported GPT-2 with ONNX Runtime Java and your own decoding loop |
| 6. Hallucination probe | Ask out-of-distribution factual questions through an LLM API; log answers | Same probe through the vendor Java SDK; same output schema |

**Service contract (both tracks, in `shared/openapi.yaml`):** `POST /tokenize`, `POST /detokenize`, `POST /generate` (strategy, temperature, top-k, top-p). Training runs as a one-off container job; the service loads the trained checkpoint.

**Exercises**
- *Python:* Measure perplexity vs context length; ablate learned vs rotary (RoPE) positional encodings.
- *Java:* Benchmark tokens/second of your ONNX decoding loop with JMH; profile allocation and reduce garbage.
- *Cross-language:* Both BPE implementations must produce identical token IDs on the golden file (parity test).

**Discussion:** Is hallucination a bug of training or an inevitable property of generative modeling? What does this imply for RAG?

---

## Module 2 — Representation Learning & Text Embeddings

**Objectives:** Understand how semantic meaning is encoded in vector spaces and how embedding models are trained and evaluated.

**Topics**
- 2.1 Distributional semantics: word2vec, GloVe → contextual embeddings (ELMo, BERT)
- 2.2 Similarity geometry: cosine vs dot product vs L2; normalization; anisotropy and hubness
- 2.3 Contrastive learning: InfoNCE loss, in-batch negatives, temperature, hard-negative mining
- 2.4 Bi-encoders vs cross-encoders vs late-interaction models — the accuracy/efficiency frontier
- 2.5 Sentence embedding models: Sentence-BERT, SimCSE, E5, GTE/BGE-style families, instruction-tuned embedders, LLM-based embedders
- 2.6 Matryoshka representation learning; binary & scalar quantization of embeddings
- 2.7 Multilingual and cross-lingual embeddings; domain shift
- 2.8 Multimodal embeddings: CLIP-style contrastive vision–language models
- 2.9 Embedding benchmarks: MTEB, BEIR; pitfalls in leaderboard interpretation

**Key readings**
- Reimers & Gurevych, 2019 — *Sentence-BERT*
- Gao, Yao & Chen, 2021 — *SimCSE*
- Wang et al., 2022 — *Text Embeddings by Weakly-Supervised Contrastive Pre-training (E5)*
- Kusupati et al., 2022 — *Matryoshka Representation Learning*
- Muennighoff et al., 2023 — *MTEB: Massive Text Embedding Benchmark*
- Radford et al., 2021 — *Learning Transferable Visual Models From Natural Language Supervision (CLIP)*

**Lab 2 — Embedding Models: Use, Train, Evaluate** · *Shared assets:* BEIR subset (e.g., SciFact, FiQA), one ONNX-exported embedding model

| Step | Python track | Java track |
|---|---|---|
| 1. Embed text | sentence-transformers `encode`; inspect pooling and normalization | Tokenize with DJL HF tokenizers, run the ONNX model with ONNX Runtime Java, implement mean pooling and L2 normalization yourself |
| 2. Similarity | Cosine / dot / L2 with NumPy; study anisotropy | Same metrics with `float[]` and then the Vector API (SIMD); compare speed |
| 3. InfoNCE | Implement InfoNCE with in-batch negatives in PyTorch; fine-tune a bi-encoder | Implement the InfoNCE forward pass in Java and verify the loss matches Python on a fixed batch |
| 4. Hard negatives | Mine hard negatives with BM25 and retrain | Mine hard negatives with Lucene BM25; export training triples as JSONL for the Python trainer |
| 5. Serve fine-tuned model | Export the fine-tuned model to ONNX | Load the exported model in Java and serve it behind a batching embedding service |
| 6. Evaluate | Write TREC run files; score nDCG@10 with `ir_measures` | Write TREC run files from Java; implement nDCG@10 yourself and check against `trec_eval` |

**Service contract (both tracks, in `shared/openapi.yaml`):** `POST /embed` (batch), `POST /similarity`. Fine-tuning runs as a container job; the service serves the exported ONNX model.

**Exercises**
- *Python:* Compare in-batch vs hard negatives; plot Matryoshka truncation (dimension vs nDCG); UMAP visualization.
- *Java:* Implement int8 and binary quantization of embeddings and measure recall loss and memory saved; measure batching throughput with virtual threads.
- *Cross-language:* Java embeddings for 1,000 sentences must match Python's (cosine ≥ 0.9999) for the same ONNX model.

**Discussion:** Why do embeddings that top MTEB sometimes underperform on a private domain corpus?

---

## Module 3 — Information Retrieval Foundations

**Objectives:** Ground RAG in five decades of IR science: models, indexing, and evaluation.

**Topics**
- 3.1 The retrieval problem: relevance, information needs, queries vs documents
- 3.2 Boolean and vector-space models; TF-IDF
- 3.3 Probabilistic relevance framework and **BM25** (derivation, parameters k1 and b)
- 3.4 Inverted indexes, posting lists, compression, query processing (WAND, MaxScore)
- 3.5 Query expansion and pseudo-relevance feedback (Rocchio, RM3)
- 3.6 Dense retrieval: DPR; training dense retrievers
- 3.7 Learned sparse retrieval: SPLADE; document expansion (doc2query)
- 3.8 Late interaction: ColBERT, ColBERTv2, PLAID
- 3.9 Learning to rank: pointwise / pairwise / listwise; neural rerankers (monoBERT, monoT5), LLM rerankers (pointwise, listwise e.g. RankGPT-style)
- 3.10 **IR evaluation**: precision, recall@k, MRR, MAP, nDCG; Cranfield paradigm; pooling; relevance judgments; statistical significance in IR

**Key readings**
- Manning, Raghavan & Schütze — *Introduction to Information Retrieval* (Ch. 1–8, 11)
- Robertson & Zaragoza, 2009 — *The Probabilistic Relevance Framework: BM25 and Beyond*
- Karpukhin et al., 2020 — *Dense Passage Retrieval for Open-Domain QA*
- Khattab & Zaharia, 2020 — *ColBERT*; Santhanam et al., 2022 — *ColBERTv2*
- Formal et al., 2021 — *SPLADE*
- Nogueira & Cho, 2019 — *Passage Re-ranking with BERT*
- Thakur et al., 2021 — *BEIR: A Heterogeneous Benchmark for Zero-shot IR*

**Lab 3 — Search Engine from Scratch** · *Shared assets:* MS MARCO passage subset and BEIR subset, qrels, golden BM25 scores

| Step | Python track | Java track |
|---|---|---|
| 1. Text analysis | Write a tokenizer, stop-word filter, and Porter stemmer pipeline | Same pipeline by hand; then compare with Lucene `EnglishAnalyzer` |
| 2. Inverted index | Dict-of-postings index with document frequencies and lengths | `HashMap<String, int[]>` postings with variable-byte compression |
| 3. BM25 | Implement BM25 scoring with tunable k1 and b | Implement BM25; then index with Apache Lucene and `BM25Similarity` |
| 4. Production toolkit | Pyserini (Python bindings over Lucene / Anserini) | Anserini / Lucene directly |
| 5. Dense retrieval | Reuse Lab 2 embeddings; brute-force top-k | Reuse Lab 2 Java embedding service; brute-force top-k |
| 6. Reranking | sentence-transformers `CrossEncoder` over top-100 | Cross-encoder ONNX model via ONNX Runtime Java over top-100 |
| 7. Evaluation & significance | nDCG@10, Recall@100, MRR; paired randomization test with SciPy | Same metrics in Java; paired t-test with Apache Commons Math |

**Service contract (both tracks, in `shared/openapi.yaml`):** `POST /documents` (index), `GET /search?q=&k=&mode=bm25|dense|rerank`. Integration tests use a Testcontainers OpenSearch/Lucene index.

**Exercises**
- *Python:* Grid-search k1 and b; plot sensitivity on two BEIR datasets.
- *Java:* Explain score differences between your BM25 and Lucene's (IDF variant, length-norm encoding); add WAND early termination and measure the speed-up.
- *Cross-language:* Both from-scratch BM25 implementations must produce identical TREC run files on the golden queries.

**Discussion:** Why is BM25 still a strong baseline? When do dense models fail (entities, rare terms, numbers)?

---

## Module 4 — Vector Search & Approximate Nearest Neighbors

**Objectives:** Master the algorithms and systems that make retrieval over billions of vectors feasible.

**Topics**
- 4.1 Exact k-NN and the curse of dimensionality
- 4.2 Tree and hashing methods: k-d trees, LSH
- 4.3 Graph-based ANN: NSW, **HNSW** (construction, parameters M, efConstruction, efSearch)
- 4.4 Clustering-based: IVF; quantization: **product quantization (PQ)**, OPQ, scalar & binary quantization
- 4.5 Disk-based & large-scale: DiskANN; ScaNN (anisotropic quantization)
- 4.6 Filtered search, hybrid (sparse + dense) indexes, multi-vector indexes
- 4.7 Updates, deletes, and index freshness
- 4.8 Vector database architecture: sharding, replication, consistency, metadata filtering
- 4.9 Benchmarking ANN: recall vs QPS vs memory Pareto curves (ann-benchmarks methodology)

**Key readings**
- Malkov & Yashunin, 2018 — *Efficient and Robust ANN Search Using HNSW Graphs*
- Jégou, Douze & Schmid, 2011 — *Product Quantization for Nearest Neighbor Search*
- Johnson, Douze & Jégou, 2019 — *Billion-scale Similarity Search with GPUs (FAISS)*
- Subramanya et al., 2019 — *DiskANN*
- Guo et al., 2020 — *Accelerating Large-Scale Inference with Anisotropic Vector Quantization (ScaNN)*

**Lab 4 — Approximate Nearest Neighbor Search** · *Shared assets:* 1M-vector embedding set with ground-truth neighbors

| Step | Python track | Java track |
|---|---|---|
| 1. Exact baseline | Brute-force k-NN with NumPy matrix multiply | Brute-force k-NN with the Vector API; multithreaded with virtual threads |
| 2. HNSW from scratch | Layered graph, greedy search, neighbor selection heuristic | Same algorithm with primitive arrays (avoid boxing); concurrent reads |
| 3. Product quantization | k-means codebooks, encoding, asymmetric distance tables | Same, using Smile k-means or your own |
| 4. Libraries | FAISS (`IndexHNSWFlat`, `IndexIVFPQ`), hnswlib | Lucene HNSW (`KnnFloatVectorField`, `KnnFloatVectorQuery`), JVector |
| 5. Benchmark harness | `time.perf_counter`, memory tracking; recall@10 vs QPS plots | JMH benchmarks with proper warm-up; recall@10 vs QPS vs heap |
| 6. Filtered search | Pre- vs post-filtering with metadata | Lucene filtered k-NN queries |

**Service contract (both tracks, in `shared/openapi.yaml`):** `POST /vectors`, `POST /knn` (index type flat|hnsw|pq, filters). Benchmarks run as a container job against the running service.

**Exercises**
- *Python:* Measure how restrictive metadata filters degrade recall in post-filtering vs pre-filtering.
- *Java:* Study the effect of JIT warm-up, GC choice (G1 vs ZGC), and thread count on tail latency.
- *Cross-language:* Plot both HNSW implementations and both libraries on one Pareto chart; explain differences (GIL, JIT, memory layout).

---

# Part II — Retrieval-Augmented Generation

## Module 5 — RAG Fundamentals

**Objectives:** Understand the formal RAG model, its historical lineage, and the canonical pipeline.

**Topics**
- 5.1 Motivation: parametric vs non-parametric memory; attribution; updatability; privacy
- 5.2 Probabilistic formulation: marginalizing over retrieved documents; RAG-Sequence vs RAG-Token
- 5.3 Historical lineage: open-domain QA (DrQA), REALM, RAG, Fusion-in-Decoder, RETRO, Atlas, kNN-LM
- 5.4 The canonical pipeline: ingest → chunk → embed → index → retrieve → (rerank) → prompt → generate → cite
- 5.5 Prompt construction: context ordering, formatting, instructions for grounding and abstention
- 5.6 Context utilization: "lost in the middle"; distractor sensitivity; context-length vs quality
- 5.7 Long-context models vs RAG: complementarity, cost, and empirical trade-offs
- 5.8 Citations and attribution: inline citation, post-hoc attribution, verifiability
- 5.9 Taxonomy of RAG paradigms: naive, advanced, modular, agentic

**Key readings**
- Lewis et al., 2020 — *Retrieval-Augmented Generation for Knowledge-Intensive NLP Tasks*
- Guu et al., 2020 — *REALM*
- Izacard & Grave, 2021 — *Leveraging Passage Retrieval with Generative Models (FiD)*
- Borgeaud et al., 2022 — *Improving LMs by Retrieving from Trillions of Tokens (RETRO)*
- Izacard et al., 2023 — *Atlas: Few-shot Learning with Retrieval Augmented LMs*
- Khandelwal et al., 2020 — *Generalization through Memorization: kNN-LM*
- Liu et al., 2024 — *Lost in the Middle: How Language Models Use Long Contexts*
- Gao et al., 2023 — *Retrieval-Augmented Generation for LLMs: A Survey*

**Lab 5 — Naive RAG, Four Ways** · *Shared assets:* Wikipedia subset, Natural Questions subset, prompt template, answer schema (JSONL)

| Step | Python track | Java track |
|---|---|---|
| 1. Load & chunk | Read corpus; fixed-size chunks with overlap | Same, using streams and records (`Chunk(id, docId, text, offset)`) |
| 2. Index | Your BM25 (Lab 3) + your embeddings (Lab 2) | Your Java BM25 / Lucene + your Java embedding service |
| 3. Retrieve | Top-k hybrid of the two | Top-k hybrid of the two |
| 4. Prompt | Grounding + citation + abstention instructions | Same template loaded from the shared file |
| 5. Generate | Vendor Python SDK; parse citations | Vendor Java SDK; parse citations into records |
| 6. Rebuild with a framework | LlamaIndex or LangChain | Spring AI (`ChatClient`, `VectorStore` on pgvector, `QuestionAnswerAdvisor`); optional comparison with LangChain4j |
| 7. Evaluate | Closed-book vs RAG accuracy on NQ | Same, writing predictions in the shared schema |

**Service contract (both tracks, in `shared/openapi.yaml`):** `POST /ask` → answer + citations; `POST /ask/stream` (SSE). First cloud deployment.

**Exercises**
- *Python:* Ablate context order (best-first, best-last, random) to reproduce the "lost in the middle" effect.
- *Java:* Add a streaming answer endpoint (server-sent events from Spring AI's streaming `ChatClient`) and an integration test that checks the stream with `WebTestClient`.
- *Cross-language:* Compare the four implementations (Python scratch, Python framework, Java scratch, Java framework) on accuracy, latency, and lines of code; discuss what each framework hides.

---

## Module 6 — Data Ingestion, Parsing & Chunking

**Objectives:** Treat document processing as a research problem that often dominates end-to-end quality.

**Topics**
- 6.1 Document parsing: PDFs, HTML, Office formats, scanned documents (OCR), layout analysis
- 6.2 Tables, figures, equations, and code: structure-preserving extraction
- 6.3 Vision-based document retrieval (page-image embeddings; ColPali-style late interaction)
- 6.4 Chunking strategies: fixed-size, recursive, sentence/semantic, structure-aware (headings), sliding windows, parent–child / small-to-big
- 6.5 Contextual chunk enrichment: prepending document context, summaries, titles; late chunking
- 6.6 Metadata extraction and schema design for filtering
- 6.7 Deduplication, near-duplicate detection (MinHash), data quality, PII redaction
- 6.8 Incremental ingestion, versioning, and freshness; access control (document-level ACLs)
- 6.9 Experimental methodology for chunking ablations

**Key readings**
- Faysse et al., 2024 — *ColPali: Efficient Document Retrieval with Vision Language Models*
- Günther et al., 2024 — *Late Chunking: Contextual Chunk Embeddings*
- Anthropic, 2024 — *Introducing Contextual Retrieval* (technical blog)
- Chen et al., 2023 — *Dense X Retrieval: What Retrieval Granularity Should We Use?* (propositions)

**Lab 6 — Ingestion Pipeline & Chunking Ablation** · *Shared assets:* messy PDF corpus (tables, scans, multi-column), QA set with gold evidence spans

| Step | Python track | Java track |
|---|---|---|
| 1. Parse | PyMuPDF / pdfplumber; Docling or unstructured for layout | Apache Tika and PDFBox; layout-aware text extraction |
| 2. Tables & OCR | pdfplumber tables; OCR with Tesseract (pytesseract) | Tabula-java for tables; Tess4J for OCR |
| 3. Chunker interface | `Chunker` Protocol with 5 strategies (fixed, recursive, sentence, semantic, heading-aware) | `sealed interface Chunker` with 5 implementations |
| 4. Contextual enrichment | Prepend LLM-generated document context to each chunk | Same, with parallel LLM calls on virtual threads |
| 5. Deduplication | MinHash with `datasketch` | Implement MinHash + LSH banding yourself |
| 6. Incremental ingestion | Content hashes; re-embed only changed chunks | Same; store chunks with ACL metadata in Lucene or pgvector (JDBC) |
| 7. Ablation | 5 strategies × 2 sizes; recall@k and answer quality with bootstrap CIs | Same ablation through the Java pipeline |

**Service contract (both tracks, in `shared/openapi.yaml`):** `POST /ingest` (file upload, async job), `GET /jobs/{id}`, `GET /documents/{id}/chunks?strategy=`. Integration tests with pgvector in Testcontainers.

**Exercises**
- *Python:* Implement late chunking and compare with contextual enrichment.
- *Java:* Build the pipeline as a streaming job (Spring Batch or plain executors) that resumes after failure.
- *Cross-language:* Score table-extraction accuracy of the Python and Java parsers on the same 30 PDFs; report which parser wins on which document type.

---

## Module 7 — Advanced Retrieval & Query Understanding

**Objectives:** Go beyond single-vector top-k retrieval.

**Topics**
- 7.1 Hybrid retrieval: score normalization, convex combination, **Reciprocal Rank Fusion**
- 7.2 Reranking stage design: cross-encoders, late interaction, LLM rerankers; cost/latency budgets
- 7.3 Query transformation: rewriting, expansion, multi-query, step-back prompting
- 7.4 Hypothetical document embeddings (HyDE)
- 7.5 Query decomposition for multi-hop questions; iterative retrieval
- 7.6 Query routing and classification: choosing indexes, tools, or no-retrieval
- 7.7 Conversational retrieval: coreference and query contextualization in multi-turn chat
- 7.8 Structured retrieval: text-to-SQL, metadata filters from natural language, knowledge-base QA
- 7.9 Diversity and redundancy: MMR, coverage
- 7.10 Programmatic pipeline optimization (DSPy-style compiled prompts & modules)

**Key readings**
- Cormack, Clarke & Büttcher, 2009 — *Reciprocal Rank Fusion*
- Gao et al., 2023 — *Precise Zero-Shot Dense Retrieval without Relevance Labels (HyDE)*
- Zheng et al., 2024 — *Take a Step Back: Evoking Reasoning via Abstraction*
- Press et al., 2023 — *Measuring and Narrowing the Compositionality Gap (Self-Ask)*
- Trivedi et al., 2023 — *Interleaving Retrieval with Chain-of-Thought (IRCoT)*
- Carbonell & Goldstein, 1998 — *Maximal Marginal Relevance*
- Khattab et al., 2023 — *DSPy: Compiling Declarative LM Calls into Self-Improving Pipelines*

**Lab 7 — Advanced Retrieval Stack** · *Shared assets:* HotpotQA subset, ablation table template

| Step | Python track | Java track |
|---|---|---|
| 1. Hybrid + RRF | Implement score normalization and Reciprocal Rank Fusion | Same; then compare with OpenSearch/Elasticsearch hybrid queries via the Java client |
| 2. Reranking | Cross-encoder and LLM listwise reranker | Cross-encoder (ONNX) and LLM listwise reranker |
| 3. Query transformation | Rewriting, multi-query, HyDE, step-back via LLM | Same, with structured LLM output into records |
| 4. Decomposition | Self-Ask style sub-question loop for multi-hop | Same loop |
| 5. Routing | Classifier that picks index / no retrieval | Same; implement as a `switch` over a sealed `Route` type |
| 6. Framework version | LlamaIndex query engines; DSPy modules | Spring AI modular RAG (`RetrievalAugmentationAdvisor` with query transformers, query expanders, and document joiners); optional comparison with LangChain4j `RetrievalAugmentor` |
| 7. Ablation | Add one component at a time; marginal gains with CIs | Same ablation |

**Service contract (both tracks, in `shared/openapi.yaml`):** `POST /ask` with a retrieval config in the request (hybrid, rerank, rewrite, HyDE, routing) so the ablation runs through the API.

**Exercises**
- *Python:* Use DSPy to optimize the query-rewriting prompt and measure the gain over a hand-written prompt.
- *Java:* Run multi-query retrieval in parallel with `CompletableFuture` (or structured concurrency), with per-call timeouts and partial-result handling.
- *Cross-language:* The two ablation tables should agree within confidence intervals; investigate any component where they disagree.

---

## Module 8 — Advanced RAG Architectures

**Objectives:** Study research architectures that make retrieval adaptive, self-correcting, hierarchical, or structured.

**Topics**
- 8.1 Adaptive retrieval: when to retrieve (FLARE, Adaptive-RAG)
- 8.2 Self-reflective RAG: reflection tokens and critique (Self-RAG)
- 8.3 Corrective RAG: retrieval quality evaluation and fallback (CRAG)
- 8.4 Hierarchical / summarization trees (RAPTOR)
- 8.5 **Graph RAG**: knowledge-graph construction with LLMs, entity linking, community summarization, local vs global queries
- 8.6 Knowledge graphs + LLMs: KGQA, graph traversal as retrieval
- 8.7 Multimodal RAG: images, tables, charts, audio, video
- 8.8 Retrieval for code (repository-level RAG)
- 8.9 Memory-augmented & cache-augmented generation; KV-cache reuse
- 8.10 Context compression: extractive/abstractive compression, token pruning

**Key readings**
- Jiang et al., 2023 — *Active Retrieval Augmented Generation (FLARE)*
- Asai et al., 2024 — *Self-RAG: Learning to Retrieve, Generate, and Critique*
- Yan et al., 2024 — *Corrective Retrieval Augmented Generation*
- Jeong et al., 2024 — *Adaptive-RAG*
- Sarthi et al., 2024 — *RAPTOR: Recursive Abstractive Processing for Tree-Organized Retrieval*
- Edge et al., 2024 — *From Local to Global: A Graph RAG Approach to Query-Focused Summarization*
- Xu, Shi & Choi, 2024 — *RECOMP: Improving RAG with Compression and Selective Augmentation*

**Lab 8 — Reproduce an Advanced RAG Architecture** · *Shared assets:* shared corpus, local and global (sensemaking) question sets

Students implement **CRAG** in both languages and pick **one** of RAPTOR or GraphRAG to implement in both.

| Step | Python track | Java track |
|---|---|---|
| 1. Control flow as a state machine | CRAG as a LangGraph state graph (retrieve → grade → correct / web-search → generate) | CRAG as an explicit state machine: `sealed interface State` + records + `switch` pattern matching; then wire the steps as Spring AI advisors and Spring beans |
| 2. Retrieval grader | LLM grader with structured output (Pydantic) | LLM grader with structured output into records (Jackson + JSON Schema) |
| 3a. RAPTOR | Embed chunks → UMAP + Gaussian mixture clustering (scikit-learn) → recursive summaries | Clustering with Smile (GMM / k-means) → recursive summaries |
| 3b. GraphRAG | LLM entity/relation extraction → networkx graph → Leiden communities (igraph / graspologic) → community summaries | LLM extraction → JGraphT or Neo4j (Java driver) → Louvain/Leiden via Neo4j Graph Data Science → community summaries |
| 4. Query modes | Local (entity) and global (community map-reduce) search | Same two modes |
| 5. Evaluate | Compare vs Lab 7 on local and global questions | Same evaluation in the shared schema |

**Service contract (both tracks, in `shared/openapi.yaml`):** `POST /ask?mode=crag|raptor|graphrag`, `GET /graph/entities/{name}`. Neo4j / graph store runs in Compose.

**Exercises**
- *Python:* Add Self-RAG-style critique (relevance, support, usefulness scores) to your CRAG graph.
- *Java:* Persist the knowledge graph in Neo4j and implement graph traversal (Cypher) as a retrieval method.
- *Cross-language:* Run both state machines on the same 50 questions and diff the state transitions taken; explain divergences.

**Seminar:** Student-led critical reviews of 2–3 recent RAG papers: claims, baselines, and threats to validity.

---

## Module 9 — Evaluating RAG Systems

**Objectives:** Build trustworthy evaluation methodology — the core skill of a research scientist.

**Topics**
- 9.1 What to measure: component-level (retrieval) vs end-to-end (answer) metrics
- 9.2 Retrieval metrics revisited: context recall/precision, coverage of gold evidence
- 9.3 Generation metrics: exact match, F1, ROUGE/BLEU limitations, semantic similarity
- 9.4 **Faithfulness / groundedness**, answer relevance, citation precision & recall, attribution (AIS)
- 9.5 **LLM-as-a-judge**: protocol design, rubrics, pairwise vs pointwise, known biases (position, verbosity, self-preference), calibration against human labels, inter-annotator agreement (Cohen's κ, Krippendorff's α)
- 9.6 Frameworks: RAGAS, ARES, and custom harnesses
- 9.7 Benchmarks: Natural Questions, TriviaQA, HotpotQA, MuSiQue, MS MARCO, KILT, BEIR, CRAG benchmark, long-form QA (ASQA, ELI5)
- 9.8 Building domain test sets: synthetic question generation, adversarial & unanswerable questions, stratification
- 9.9 Statistics: bootstrap CIs, paired tests, power analysis, multiple comparisons, variance across seeds and prompts
- 9.10 Contamination and leakage; online evaluation (A/B tests, interleaving, user feedback)

**Key readings**
- Es et al., 2024 — *RAGAS: Automated Evaluation of Retrieval Augmented Generation*
- Saad-Falcon et al., 2024 — *ARES: An Automated Evaluation Framework for RAG*
- Zheng et al., 2023 — *Judging LLM-as-a-Judge with MT-Bench and Chatbot Arena*
- Rashkin et al., 2023 — *Measuring Attribution in Natural Language Generation Models (AIS)*
- Gao et al., 2023 — *Enabling LLMs to Generate Text with Citations (ALCE)*
- Petroni et al., 2021 — *KILT: a Benchmark for Knowledge Intensive Language Tasks*
- Miller, 2024 — *Adding Error Bars to Evals: A Statistical Approach to LM Evaluations*

**Lab 9 — A Trustworthy Evaluation Harness** · *Shared assets:* domain corpus, prediction/judgment JSONL schemas, human-label template

| Step | Python track | Java track |
|---|---|---|
| 1. Test set | Generate 200 candidate questions with an LLM (incl. unanswerable); filter and stratify | Same generator in Java; write the same JSONL format |
| 2. Retrieval metrics | Context recall/precision against gold evidence | Same metrics as a small Java library |
| 3. LLM judge | Faithfulness and relevance rubrics; structured verdicts with Pydantic | Same rubrics; structured verdicts into records |
| 4. Judge validation | Collect 50 human labels; Cohen's κ with scikit-learn | Implement Cohen's κ and Krippendorff's α yourself |
| 5. Frameworks | Compare your judge with RAGAS | Run the judge as JUnit 5 `@ParameterizedTest` cases so evaluations run in CI |
| 6. Statistics | Bootstrap CIs and paired tests with SciPy | Bootstrap and paired tests with Apache Commons Math |
| 7. Report | Compare three RAG variants | Same three variants |

**Service contract (both tracks, in `shared/openapi.yaml`):** `POST /evaluations` (run a test set against any service URL), `GET /evaluations/{id}/report`. The evaluator is itself a service and is reused as the CI gate in later labs.

**Exercises**
- *Python:* Measure LLM-judge position and verbosity bias by swapping and padding answers.
- *Java:* Make the harness fail a build when faithfulness drops by more than a set threshold (regression gate).
- *Cross-language:* Cross-evaluation — run the Python harness on the Java system's predictions and vice versa; both harnesses must report the same numbers within rounding.

---

## Module 10 — Training & Optimizing RAG Components

**Objectives:** Move from prompting to learning — adapt retrievers, rerankers, and generators to a domain.

**Topics**
- 10.1 Fine-tuning embedding models: data generation, hard-negative mining, false-negative handling
- 10.2 Knowledge distillation: cross-encoder → bi-encoder; LLM → reranker
- 10.3 Synthetic training data with LLMs (InPars / Promptagator-style); quality filtering
- 10.4 Joint / end-to-end retriever–reader training (REALM, Atlas, RA-DIT)
- 10.5 Generator fine-tuning for grounding: training with distractors (RAFT), abstention training
- 10.6 Parameter-efficient fine-tuning: LoRA, QLoRA; adapters for domain RAG
- 10.7 RAG vs fine-tuning vs long context: an empirical decision framework for knowledge injection
- 10.8 Unlearning, data deletion, and the advantages of non-parametric memory

**Key readings**
- Bonifacio et al., 2022 — *InPars*; Dai et al., 2023 — *Promptagator*
- Lin et al., 2024 — *RA-DIT: Retrieval-Augmented Dual Instruction Tuning*
- Zhang et al., 2024 — *RAFT: Adapting Language Model to Domain Specific RAG*
- Hu et al., 2022 — *LoRA*; Dettmers et al., 2023 — *QLoRA*
- Ovadia et al., 2024 — *Fine-Tuning or Retrieval? Comparing Knowledge Injection in LLMs*

**Lab 10 — Domain Adaptation of Retriever and Generator** · *Shared assets:* domain corpus, held-out test set from Lab 9

This lab follows a common industry split: the **Java track owns the data and serving pipeline**,
the **Python track owns training**. Every student does both halves.

| Step | Python track | Java track |
|---|---|---|
| 1. Synthetic queries | InPars-style query generation with an LLM | Same generator as a concurrent Java pipeline (virtual threads, rate limiting, retries) |
| 2. Filtering & hard negatives | Filter with a cross-encoder; mine negatives with BM25 / dense retrieval | Filter and mine negatives with Lucene; detect likely false negatives |
| 3. Fine-tune retriever | sentence-transformers fine-tuning with mined negatives | — (consumes the training triples exported in step 2) |
| 4. Generator fine-tuning | LoRA / QLoRA with PEFT + TRL on RAFT-style data (with distractor documents) | Build the RAFT dataset (question, oracle doc, distractors, answer) in Java |
| 5. Export & serve | Export retriever to ONNX; serve the LoRA-merged generator with vLLM | Load the fine-tuned retriever via ONNX Runtime Java; call the vLLM server from Java |
| 6. Evaluate | nDCG and faithfulness vs base models | Same evaluation through the Java pipeline |

**Service contract (both tracks, in `shared/openapi.yaml`):** Python: `POST /embed?model=base|tuned`; Java: `POST /synthetic-queries`, `POST /datasets/raft`. Training runs as a GPU container job (`docker compose run trainer`).

**Exercises**
- *Python:* Ablate the number of distractor documents in RAFT training and its effect on faithfulness.
- *Java:* Hot-swap the base vs fine-tuned retriever at runtime and run an A/B comparison in the service.
- *Cross-language:* Confirm the ONNX-exported retriever gives identical rankings in Python and Java on the test set.

---

# Part III — AI Agents

## Module 11 — Foundations of Agency

**Objectives:** Connect LLM agents to classical AI and decision theory; establish formal vocabulary.

**Topics**
- 11.1 What is an agent? Rational agents, environments (observable, stochastic, sequential, multi-agent)
- 11.2 Classical architectures: reactive, deliberative, BDI, hybrid; SOAR and cognitive architectures
- 11.3 Sequential decision making: MDPs, POMDPs, policies, value functions, planning vs learning
- 11.4 The LLM as a policy: observation → thought → action loop; the environment as tools + context
- 11.5 Seminal LLM agent patterns: MRKL, ReAct, Toolformer, plan-and-execute
- 11.6 Cognitive Architectures for Language Agents (CoALA): memory, action space, decision procedure
- 11.7 Workflows vs agents: a spectrum of autonomy; when *not* to build an agent
- 11.8 Agent design patterns: prompt chaining, routing, parallelization, orchestrator–workers, evaluator–optimizer
- 11.9 Context engineering: what the model sees at each step is the core design variable

**Key readings**
- Russell & Norvig — *Artificial Intelligence: A Modern Approach* (Ch. 2, 17)
- Sutton & Barto — *Reinforcement Learning: An Introduction* (Ch. 1, 3)
- Yao et al., 2023 — *ReAct: Synergizing Reasoning and Acting in Language Models*
- Karpas et al., 2022 — *MRKL Systems*
- Sumers et al., 2024 — *Cognitive Architectures for Language Agents (CoALA)*
- Wang et al., 2024 — *A Survey on Large Language Model based Autonomous Agents*
- Anthropic, 2024 — *Building Effective Agents* (engineering essay)

**Lab 11 — ReAct Agent from Scratch** · *Shared assets:* multi-step QA set, trajectory JSONL schema

| Step | Python track | Java track |
|---|---|---|
| 1. Agent loop | `while` loop: model → parse action → run tool → append observation; step limit | Same loop; agent state as an immutable record, actions as a sealed type |
| 2. Tool registry | Functions + Pydantic models → JSON Schema tool definitions | `Tool` interface + annotated methods; generate JSON Schema from records (victools / Jackson) |
| 3. Tools | Calculator, search (your Lab 7 retriever), Python code runner in a subprocess sandbox | Calculator, search (your Java retriever), Java code runner using the JShell API (`jdk.jshell`) in a separate process |
| 4. Native function calling | Vendor SDK tool-use API | Vendor Java SDK tool-use API |
| 5. Trajectory logging | Log each step to JSONL in the shared schema | Same schema |
| 6. Framework version | LangGraph prebuilt ReAct agent | Spring AI tool calling (`@Tool` methods registered with `ChatClient`); optional comparison with LangChain4j `AiServices` |
| 7. Evaluate | ReAct vs chain-of-thought-only accuracy and cost | Same comparison |

**Service contract (both tracks, in `shared/openapi.yaml`):** `POST /agent/runs`, `GET /agent/runs/{id}` (status + trajectory). The code-execution tool runs in a separate locked-down container, never inside the API container.

**Exercises**
- *Python:* Add a self-check step before the final answer; measure the effect on accuracy and cost.
- *Java:* Enforce per-tool timeouts and a total token budget; make the agent recover from tool exceptions.
- *Cross-language:* Replay a Python trajectory through the Java agent's tools (and vice versa) to check tool behavior is identical.

---

## Module 12 — Tool Use, Function Calling & Interoperability

**Objectives:** Engineer reliable interfaces between models and the world.

**Topics**
- 12.1 Function calling: JSON-Schema tool definitions, tool choice, parallel tool calls
- 12.2 Structured outputs and constrained decoding; schema validation and repair
- 12.3 Tool design as interface design: naming, descriptions, granularity, error messages, idempotency
- 12.4 Code as action: code-interpreter agents, sandboxed execution
- 12.5 Learning to use tools: Toolformer, Gorilla, ToolLLM; API retrieval for large toolsets
- 12.6 **Model Context Protocol (MCP)**: servers, clients, tools/resources/prompts, transport, security model
- 12.7 Agent-to-agent protocols and interoperability standards
- 12.8 Error handling, retries, timeouts, and human-in-the-loop approval gates
- 12.9 Evaluating tool use: Berkeley Function Calling Leaderboard methodology, ToolBench

**Key readings**
- Schick et al., 2023 — *Toolformer: Language Models Can Teach Themselves to Use Tools*
- Patil et al., 2023 — *Gorilla: LLM Connected with Massive APIs*
- Qin et al., 2024 — *ToolLLM: Facilitating LLMs to Master 16000+ Real-world APIs*
- Wang et al., 2024 — *Executable Code Actions Elicit Better LLM Agents (CodeAct)*
- Model Context Protocol specification (modelcontextprotocol.io)

**Lab 12 — MCP Servers and Cross-Language Tool Interoperability** · *Shared assets:* tool-selection benchmark (requests + correct tool)

| Step | Python track | Java track |
|---|---|---|
| 1. Structured outputs | Pydantic schemas; validation and repair loop | Records + JSON Schema; Jackson validation and repair loop |
| 2. MCP server | MCP Python SDK (FastMCP) mounted in the FastAPI app: expose your RAG search as a tool and the corpus as resources | Spring AI MCP server starter in the Spring Boot app: expose the same tool and resources |
| 3. Transports | stdio and Streamable HTTP | stdio and Streamable HTTP |
| 4. MCP client | Agent connects to MCP servers and lists tools dynamically | Agent connects with the Spring AI MCP client starter |
| 5. Human approval | Approval gate before any write-action tool | Same gate, implemented as an interceptor around tool execution |
| 6. Tool-description experiment | Vary description quality; measure tool-selection accuracy | Same experiment |

**Service contract (both tracks, in `shared/openapi.yaml`):** REST endpoints from Lab 11 plus an MCP endpoint (`/mcp`, Streamable HTTP) on the same service. Acceptance tests connect an MCP client to each container.

**Exercises**
- *Python:* Add a tool-retrieval step when more than 50 tools are available and measure accuracy vs offering all tools.
- *Java:* Add authentication and per-tool authorization to the HTTP MCP server.
- *Cross-language:* **Interop test** — the Python agent uses the Java MCP server and the Java agent uses the Python MCP server; both must pass the same tool-selection benchmark.

---

## Module 13 — Reasoning & Planning

**Objectives:** Understand the methods — and the science — of making models reason and plan over multiple steps.

**Topics**
- 13.1 Chain-of-thought prompting; zero-shot CoT; faithfulness of reasoning traces
- 13.2 Self-consistency and majority voting; verifiers and process vs outcome reward models
- 13.3 Search over thoughts: Tree-of-Thoughts, Graph-of-Thoughts, beam search over reasoning
- 13.4 Monte Carlo Tree Search for language agents (LATS)
- 13.5 Self-critique and refinement: Self-Refine, Reflexion; limits of self-correction
- 13.6 Plan-and-execute, hierarchical task decomposition, replanning
- 13.7 Classical planning meets LLMs: PDDL, LLM+P, LLM-modulo frameworks; can LLMs plan?
- 13.8 **Test-time compute scaling** and reasoning models trained with RL
- 13.9 World models and simulation for planning

**Key readings**
- Wei et al., 2022 — *Chain-of-Thought Prompting Elicits Reasoning*
- Wang et al., 2023 — *Self-Consistency Improves Chain of Thought Reasoning*
- Yao et al., 2023 — *Tree of Thoughts*; Besta et al., 2024 — *Graph of Thoughts*
- Shinn et al., 2023 — *Reflexion*; Madaan et al., 2023 — *Self-Refine*
- Zhou et al., 2024 — *Language Agent Tree Search (LATS)*
- Lightman et al., 2024 — *Let's Verify Step by Step*
- Huang et al., 2024 — *Large Language Models Cannot Self-Correct Reasoning Yet*
- Kambhampati et al., 2024 — *LLMs Can't Plan, But Can Help Planning in LLM-Modulo Frameworks*
- Snell et al., 2024 — *Scaling LLM Test-Time Compute Optimally*

**Lab 13 — Reasoning Methods and Test-Time Scaling** · *Shared assets:* puzzle/planning benchmark (e.g., Game of 24, Blocksworld), token-accounting schema

| Step | Python track | Java track |
|---|---|---|
| 1. Chain-of-thought baseline | Zero-shot and few-shot CoT | Same prompts |
| 2. Self-consistency | Sample N paths in parallel with `asyncio.gather`; majority vote | Sample N paths in parallel on virtual threads; majority vote |
| 3. Tree-of-Thoughts | BFS over thoughts with an LLM value function | Same, with a `PriorityQueue` of thought nodes |
| 4. Reflexion | Episodic reflection memory across attempts | Same |
| 5. Classical planner hybrid | Generate PDDL with an LLM; solve with a planner; validate the plan | Same pipeline, calling the planner as a subprocess |
| 6. Scaling curves | Accuracy vs tokens with matplotlib | Export CSV and plot with XChart or the shared plotting notebook |

**Service contract (both tracks, in `shared/openapi.yaml`):** `POST /solve` (method cot|self-consistency|tot|reflexion, token budget) → answer + token usage.

**Exercises**
- *Python:* Add a learned or LLM verifier for best-of-N and compare with majority vote.
- *Java:* Implement LATS-style Monte Carlo Tree Search with a configurable compute budget.
- *Cross-language:* Overlay both tracks' scaling curves; any difference should be explained by sampling variance (check with CIs).

---

## Module 14 — Memory & Context Management

**Objectives:** Design agents that remember, learn from experience, and operate beyond a single context window.

**Topics**
- 14.1 Memory taxonomy: working, episodic, semantic, procedural (cognitive-science grounding)
- 14.2 Context-window management: truncation, summarization, compaction, scratchpads
- 14.3 Long-term memory stores: vector memory, key–value, knowledge graphs, files
- 14.4 Memory operations: write policies, retrieval (recency × importance × relevance), consolidation, forgetting
- 14.5 OS-inspired memory hierarchies (MemGPT); generative agents' reflection
- 14.6 Learning from experience: skill libraries (Voyager), experience replay, procedural memory
- 14.7 Personalization, user modeling, and privacy implications
- 14.8 Evaluating memory: long-horizon conversation benchmarks (e.g., LoCoMo, LongMemEval)

**Key readings**
- Park et al., 2023 — *Generative Agents: Interactive Simulacra of Human Behavior*
- Packer et al., 2023 — *MemGPT: Towards LLMs as Operating Systems*
- Wang et al., 2023 — *Voyager: An Open-Ended Embodied Agent with LLMs*
- Zhang et al., 2024 — *A Survey on the Memory Mechanism of LLM-based Agents*
- Maharana et al., 2024 — *Evaluating Very Long-Term Conversational Memory of LLM Agents (LoCoMo)*

**Lab 14 — Agent Memory Systems** · *Shared assets:* simulated-user persona scripts, memory-probe question set

| Step | Python track | Java track |
|---|---|---|
| 1. Working memory | Context compaction: summarize old turns when near the token limit | Same compaction policy |
| 2. Episodic memory | SQLite + vector index of past interactions | PostgreSQL + pgvector via JDBC (Testcontainers for tests) |
| 3. Semantic memory | LLM extracts facts into a key–value / triple store | Same extraction into a JPA / JDBC fact table |
| 4. Retrieval scoring | recency × importance × relevance (Generative Agents) | Same scoring function |
| 5. Consolidation & forgetting | Periodic merge of duplicates; decay policy | Same, as a scheduled job (`ScheduledExecutorService` or Spring `@Scheduled`) |
| 6. Framework comparison | LangGraph memory store | Spring AI `ChatMemory` advisors with a JDBC-backed chat-memory repository |
| 7. Simulated user study | 50 sessions with three memory policies | Same study |

**Service contract (both tracks, in `shared/openapi.yaml`):** `POST /sessions/{id}/messages`, `GET /users/{id}/memory`, `DELETE /users/{id}/memory`. Memory store (Postgres/pgvector) runs in Compose.

**Exercises**
- *Python:* Measure contradiction rate when user facts change over time (e.g., the user moves city).
- *Java:* Add per-user memory isolation and a "forget me" deletion endpoint; prove deletion with tests.
- *Cross-language:* Both tracks use one shared memory database schema; the Java agent must correctly recall facts written by the Python agent.

---

## Module 15 — Agentic RAG & Deep Research Agents

**Objectives:** Unify Parts II and III — retrieval as an action within an agent loop.

**Topics**
- 15.1 Retrieval as a tool: the agent decides when, what, and where to search
- 15.2 Iterative / multi-hop search loops; search-query planning; stopping criteria
- 15.3 Web-browsing agents: search APIs, page reading, source credibility
- 15.4 Deep-research agents: planning, parallel sub-agents, synthesis, long-form report generation with citations
- 15.5 Verification agents: fact-checking, claim decomposition, evidence aggregation
- 15.6 Training search agents with RL (Search-R1-style reward on outcome)
- 15.7 Cost/latency vs quality: budget-aware agentic retrieval
- 15.8 Evaluation: multi-hop QA, browsing benchmarks (e.g., BrowseComp), long-form factuality (e.g., FActScore, SAFE)

**Key readings**
- Nakano et al., 2021 — *WebGPT: Browser-assisted Question-Answering with Human Feedback*
- Trivedi et al., 2023 — *IRCoT*
- Jin et al., 2025 — *Search-R1: Training LLMs to Reason and Leverage Search Engines with RL*
- Min et al., 2023 — *FActScore: Fine-grained Atomic Evaluation of Factual Precision*
- Wei et al., 2024 — *Long-form Factuality in LLMs (SAFE)*
- Singh et al., 2025 — *Agentic Retrieval-Augmented Generation: A Survey*

**Lab 15 — Deep-Research Agent** · *Shared assets:* research-question set, report schema with claim-level citations

| Step | Python track | Java track |
|---|---|---|
| 1. Retrieval as a tool | Local RAG index and web search as agent tools | Same tools, exposed through your Lab 12 MCP server |
| 2. Planner | LLM produces a research plan (sub-questions) as structured output | Same, into a `ResearchPlan` record |
| 3. Parallel sub-agents | One searcher per sub-question with `asyncio.TaskGroup` | One searcher per sub-question with `StructuredTaskScope` (preview) or an `ExecutorService` on virtual threads |
| 4. Stopping criteria | Budget (tokens, steps) and information-gain heuristic | Same |
| 5. Synthesizer | Long-form report with inline citations | Same |
| 6. Citation verifier | Split the report into atomic claims; check each against its cited source | Same verifier |
| 7. Evaluate | FActScore-style factual precision vs the Module 8 system | Same evaluation |

**Service contract (both tracks, in `shared/openapi.yaml`):** `POST /research` (async job), `GET /research/{id}` (report), `GET /research/{id}/events` (SSE progress). Second cloud deployment.

**Exercises**
- *Python:* Ablate the number of parallel sub-agents at a fixed token budget.
- *Java:* Make the sub-agents cancellable: when the budget runs out, cancel in-flight searches cleanly and synthesize from partial results.
- *Cross-language:* Mixed system — Python planner and synthesizer with Java searcher sub-agents, connected over MCP or HTTP.

---

## Module 16 — Multi-Agent Systems

**Objectives:** Analyze when and why multiple agents outperform one — and when they don't.

**Topics**
- 16.1 Classical MAS: coordination, negotiation, contract nets, game-theoretic foundations
- 16.2 LLM multi-agent topologies: orchestrator–worker, hierarchical, peer-to-peer, blackboard
- 16.3 Role-playing and specialization (CAMEL, MetaGPT, ChatDev)
- 16.4 Multi-agent debate and collective reasoning; society-of-mind views
- 16.5 Conversation programming frameworks (AutoGen-style) and graph-based orchestration
- 16.6 Communication: shared memory vs message passing; information bottlenecks; protocol design
- 16.7 Failure taxonomy of multi-agent systems: specification errors, inter-agent misalignment, verification failures
- 16.8 Emergent behavior, social simulation, and agent-based modeling
- 16.9 Cost accounting: when does parallelism justify token overhead?

**Key readings**
- Wooldridge — *An Introduction to MultiAgent Systems* (selected chapters)
- Li et al., 2023 — *CAMEL: Communicative Agents for "Mind" Exploration*
- Hong et al., 2024 — *MetaGPT: Meta Programming for a Multi-Agent Collaborative Framework*
- Wu et al., 2023 — *AutoGen: Enabling Next-Gen LLM Applications via Multi-Agent Conversation*
- Du et al., 2023 — *Improving Factuality and Reasoning through Multiagent Debate*
- Cemri et al., 2025 — *Why Do Multi-Agent LLM Systems Fail?*

**Lab 16 — Multi-Agent Topologies at Matched Compute** · *Shared assets:* task suite, failure-annotation template (MAS failure taxonomy)

| Step | Python track | Java track |
|---|---|---|
| 1. Message passing from scratch | Agents as asyncio tasks with `asyncio.Queue` mailboxes | Agents as virtual threads with `BlockingQueue` mailboxes (actor style) |
| 2. Orchestrator–worker | Orchestrator delegates sub-tasks and merges results | Same |
| 3. Debate | N agents argue for R rounds; judge decides | Same |
| 4. Framework version | AutoGen or LangGraph multi-agent graphs | Spring AI orchestrator–worker built from `ChatClient` + tool calling; optional comparison with LangChain4j agentic workflows or Google ADK for Java |
| 5. Token accounting | Count tokens per agent and per message | Same |
| 6. Compare | Single agent vs orchestrator–worker vs debate at equal budget | Same comparison |
| 7. Failure annotation | Label 30 failed runs with the taxonomy | Same |

**Service contract (both tracks, in `shared/openapi.yaml`):** `POST /teams/runs` (topology single|orchestrator|debate, budget), `GET /teams/runs/{id}` (messages + token accounting). Each agent can run as its own container.

**Exercises**
- *Python:* Vary the debate size (agents × rounds) and find where accuracy stops improving.
- *Java:* Add supervision: restart a crashed or stuck worker agent and resume its task.
- *Cross-language:* Agents in different languages cooperate — a Python orchestrator calls Java worker agents through the A2A protocol (or MCP).

---

## Module 17 — Computer-Use, Web & Software-Engineering Agents

**Objectives:** Study agents operating in rich, realistic environments.

**Topics**
- 17.1 Environment design: observation spaces (DOM, accessibility tree, screenshots), action spaces
- 17.2 Web agents: WebShop, Mind2Web, WebArena, VisualWebArena
- 17.3 GUI / OS agents: screen understanding, grounding clicks, OSWorld
- 17.4 Software-engineering agents: repository navigation, editing, testing; agent–computer interfaces (SWE-agent)
- 17.5 Embodied agents and robotics (brief): SayCan, VLA models
- 17.6 Long-horizon reliability: error compounding, recovery, checkpointing
- 17.7 Sandboxing and reproducible environments (containers, VMs)

**Key readings**
- Yao et al., 2022 — *WebShop*; Deng et al., 2023 — *Mind2Web*
- Zhou et al., 2024 — *WebArena: A Realistic Web Environment for Building Autonomous Agents*
- Xie et al., 2024 — *OSWorld: Benchmarking Multimodal Agents for Open-Ended Tasks in Real Computer Environments*
- Jimenez et al., 2024 — *SWE-bench: Can Language Models Resolve Real-World GitHub Issues?*
- Yang et al., 2024 — *SWE-agent: Agent-Computer Interfaces Enable Automated Software Engineering*
- Ahn et al., 2022 — *Do As I Can, Not As I Say (SayCan)*

**Lab 17 — Coding and Browser Agents in Sandboxes** · *Shared assets:* issue subsets from SWE-bench Lite (Python repositories) and a Java issue benchmark (e.g., SWE-bench-java / Multi-SWE-bench Java split)

| Step | Python track | Java track |
|---|---|---|
| 1. Sandbox | Docker containers via the Docker SDK for Python | Docker containers via Testcontainers or docker-java |
| 2. Agent–computer interface | File viewer, search, line-range edit, run-tests tools | Same tools |
| 3. Code understanding | AST navigation with Python's `ast` module | AST navigation with JavaParser |
| 4. Build & test | Run `pytest` inside the sandbox | Run Maven / Gradle tests inside the sandbox |
| 5. Target benchmark | Python issues (SWE-bench Lite subset) | Java issues (Java benchmark subset) |
| 6. Browser agent (mini) | Playwright for Python on a local web app | Playwright for Java on the same web app |
| 7. Evaluate | Resolve rate, cost, steps | Same metrics |

**Service contract (both tracks, in `shared/openapi.yaml`):** `POST /issues/solve` → patch + test results. Sandboxes are separate containers started through a restricted Docker API proxy; the API container never mounts the raw Docker socket.

**Exercises**
- *Python:* Compare three interface designs (whole-file vs windowed viewer, search vs no search) on resolve rate.
- *Java:* Use compiler errors as feedback: run `javac` after each edit and feed diagnostics back to the agent.
- *Cross-language:* Run one agent on both benchmarks; analyse which failure modes are language-specific (e.g., type errors in Java, import errors in Python).

---

## Module 18 — Learning Agents: RL & Fine-Tuning for Agentic Behavior

**Objectives:** Train agent policies rather than only prompting them.

**Topics**
- 18.1 RL refresher: policy gradients, REINFORCE, actor–critic, PPO
- 18.2 RL for LLMs: RLHF pipeline, reward modeling, KL regularization, reward hacking
- 18.3 RL with verifiable rewards (RLVR); GRPO and critic-free methods
- 18.4 Multi-turn / trajectory-level RL for agents; credit assignment over tool calls
- 18.5 Agent fine-tuning from trajectories: behavior cloning, rejection sampling (STaR-style), trajectory distillation (FireAct, AgentTuning)
- 18.6 Environments & gyms for agent training; reward design; curriculum
- 18.7 Offline RL and preference optimization over trajectories
- 18.8 Self-improvement and open-endedness; risks of reward misspecification

**Key readings**
- Schulman et al., 2017 — *Proximal Policy Optimization Algorithms*
- Zelikman et al., 2022 — *STaR: Bootstrapping Reasoning with Reasoning*
- Shao et al., 2024 — *DeepSeekMath* (introduces GRPO)
- DeepSeek-AI, 2025 — *DeepSeek-R1: Incentivizing Reasoning Capability in LLMs via RL*
- Chen et al., 2023 — *FireAct: Toward Language Agent Fine-tuning*; Zeng et al., 2023 — *AgentTuning*
- Skalse et al., 2022 — *Defining and Characterizing Reward Hacking*

**Lab 18 — Training an Agent Policy** · *Shared assets:* tool-use task with a verifiable reward, environment API specification (HTTP/gRPC)

As in Lab 10, the **Java track builds the environment and reward service** and the
**Python track builds the trainer**; every student does both halves and connects them.

| Step | Python track | Java track |
|---|---|---|
| 1. Environment | Gym-style wrapper client (`reset`, `step`) | Environment server in Spring Boot: task state, tool execution, episode limits |
| 2. Verifiable reward | — (calls the reward service) | Reward service: checks final answers and tool-call validity; logs every reward decision |
| 3. Trajectory collection | Roll out a base model against the Java environment | Store trajectories (JSONL / database) with episode metadata |
| 4. Behavior cloning | SFT on successful trajectories with TRL | Filter trajectories (success, length, diversity) and export the SFT dataset |
| 5. RL | GRPO with TRL using rewards from the Java service | Scale the environment: concurrent episodes on virtual threads |
| 6. Evaluate | Compare prompted, SFT, and GRPO policies | Serve the trained policy (vLLM) and run evaluation episodes from Java |
| 7. Reward hacking audit | Inspect high-reward trajectories by hand | Add reward checks that close any exploit found |

**Service contract (both tracks, in `shared/openapi.yaml`):** Java: `POST /env/reset`, `POST /env/step`, `POST /reward`; Python: trainer as a GPU container job that calls the Java environment service.

**Exercises**
- *Python:* Ablate the KL coefficient and group size in GRPO; report reward and held-out accuracy.
- *Java:* Implement a deterministic replay mode so any episode can be reproduced exactly from its seed.
- *Cross-language:* Load-test the Java environment with the Python trainer at increasing parallelism and find the bottleneck.

---

# Part IV — Rigor, Safety & Production

## Module 19 — Evaluating Agents Scientifically

**Objectives:** Learn why agent evaluation is hard and how to do it credibly.

**Topics**
- 19.1 Outcome vs trajectory evaluation; process metrics (steps, tool errors, recoveries)
- 19.2 Benchmarks: AgentBench, GAIA, τ-bench, SWE-bench (Verified), WebArena, OSWorld, tool-use leaderboards
- 19.3 Reliability metrics: pass@k vs **pass^k** (consistency), variance across runs
- 19.4 Cost-aware evaluation: accuracy–cost Pareto frontiers; matched-budget comparisons
- 19.5 Simulated users and environments; LLM-judged trajectories; human evaluation
- 19.6 Benchmark validity: contamination, shortcuts, under-specified tasks, broken graders
- 19.7 Reproducibility: seeds, model versioning, environment snapshots, reporting standards
- 19.8 Capability elicitation and dangerous-capability evaluations

**Key readings**
- Liu et al., 2024 — *AgentBench: Evaluating LLMs as Agents*
- Mialon et al., 2024 — *GAIA: A Benchmark for General AI Assistants*
- Yao et al., 2024 — *τ-bench: A Benchmark for Tool-Agent-User Interaction*
- Kapoor et al., 2024 — *AI Agents That Matter*
- Miller, 2024 — *Adding Error Bars to Evals*

**Lab 19 — Rigorous Agent Evaluation** · *Shared assets:* τ-bench-style tasks with simulated users, evaluation-card template

| Step | Python track | Java track |
|---|---|---|
| 1. Simulated user | LLM user simulator driven by a persona and goal | Same simulator |
| 2. Repeated trials | k = 8 trials per task, run in parallel | Same, on virtual threads |
| 3. Metrics | pass@1, pass^k, cost, steps with pandas | Same metrics in Java; results written to the shared CSV schema |
| 4. Trajectory grading | LLM grader over trajectories | Same grader |
| 5. Uncertainty | Bootstrap CIs; paired comparison of two agents | Same, with Apache Commons Math |
| 6. Reproducibility | Pin model versions, seeds, and environment snapshot | Same; record them in the run metadata |
| 7. Evaluation card | One-page summary of results and limitations | Same |

**Service contract (both tracks, in `shared/openapi.yaml`):** `POST /eval/agent-runs` (k trials), `GET /eval/cards/{id}`. Runs as a scheduled CI job against the deployed agents.

**Exercises**
- *Python:* Find and fix at least one grader error or ambiguous task in the benchmark; report the effect on scores.
- *Java:* Make the evaluation suite runnable as a Gradle/Maven task in CI that publishes the evaluation card.
- *Cross-language:* Evaluate the Python and Java versions of your Lab 11 agent with the same harness; are they statistically different?

---

## Module 20 — Safety, Security & Alignment of Agentic Systems

**Objectives:** Identify, measure, and mitigate the novel risks introduced when models retrieve untrusted content and take actions.

**Topics**
- 20.1 Threat modeling for RAG and agents: assets, trust boundaries, attacker capabilities
- 20.2 **Prompt injection** — direct and **indirect** (via retrieved docs, web pages, tool outputs, emails)
- 20.3 Data exfiltration channels (markdown images, links, tool calls); the "lethal trifecta" of private data + untrusted content + external communication
- 20.4 RAG-specific attacks: corpus poisoning, knowledge poisoning, membership inference, embedding inversion
- 20.5 Jailbreaks and adversarial suffixes; automated red teaming
- 20.6 Defenses: privilege separation, dual-LLM / quarantined patterns, capability-based tool permissions, allowlists, human approval, sandboxing, output filtering, spotlighting/delimiting
- 20.7 Benchmarks for agent security (AgentDojo, InjecAgent)
- 20.8 Alignment considerations: specification gaming, deception, oversight, scalable oversight, autonomy levels
- 20.9 Privacy, PII, data governance, access control in retrieval; regulatory landscape (e.g., EU AI Act)
- 20.10 Responsible disclosure and ethics of agent research

**Key readings**
- Greshake et al., 2023 — *Not What You've Signed Up For: Compromising Real-World LLM-Integrated Applications with Indirect Prompt Injection*
- Perez & Ribeiro, 2022 — *Ignore Previous Prompt: Attack Techniques for Language Models*
- Zou et al., 2023 — *Universal and Transferable Adversarial Attacks on Aligned Language Models*
- Zou et al., 2024 — *PoisonedRAG: Knowledge Corruption Attacks to RAG*
- Debenedetti et al., 2024 — *AgentDojo: A Dynamic Environment to Evaluate Attacks and Defenses for LLM Agents*
- Ruan et al., 2024 — *Identifying the Risks of LM Agents with an LM-Emulated Sandbox (ToolEmu)*
- OWASP Top 10 for LLM Applications

**Lab 20 — Red-Teaming and Defending Agentic RAG** · *Shared assets:* injection payload library, poisoned-document set, utility task set

| Step | Python track | Java track |
|---|---|---|
| 1. Threat model | Write the threat model for your Lab 15 agent | Same template |
| 2. Attacks | Plant indirect injections and poisoned documents in the corpus | Same attacks on the Java agent |
| 3. Benchmark | Run AgentDojo-style scenarios | Port 20 scenarios as JUnit 5 security tests |
| 4. Defense A: privilege separation | Quarantined LLM reads untrusted content; privileged LLM never sees it raw | Same pattern; enforce with separate service classes |
| 5. Defense B: tool permissions | Capability checks via decorators; allowlisted domains for outbound calls | Capability tokens enforced by the type system; Spring Security method-level authorization around tools |
| 6. Output filtering | Block exfiltration channels (markdown images, unknown links) | Same filter |
| 7. Measure | Attack success rate vs utility loss | Same metrics |

**Service contract (both tracks, in `shared/openapi.yaml`):** The Lab 15 agent service with a security profile enabled, plus `GET /audit` (tool-call audit log). Security tests run in CI against the container.

**Exercises**
- *Python:* Automate attack generation with an attacker LLM and measure how quickly defenses are bypassed.
- *Java:* Add an audit log of every tool call with its trust level and approval decision.
- *Cross-language:* Attack the Java agent with payloads found against the Python agent (and vice versa); do the defenses generalize?

---

## Module 21 — Production Systems & LLMOps

**Objectives:** Translate research systems into reliable, observable, cost-efficient services.

**Topics**
- 21.1 System architecture for RAG/agent services; sync vs async; streaming
- 21.2 Inference serving: batching, PagedAttention (vLLM), speculative decoding, quantization (INT8/INT4, GPTQ/AWQ)
- 21.3 Latency & cost engineering: prompt caching, semantic caching, model cascades and routing, token budgeting
- 21.4 Observability: tracing agent trajectories, spans per tool call, OpenTelemetry-style instrumentation
- 21.5 Continuous evaluation: regression suites in CI, canaries, online metrics, feedback loops, drift detection
- 21.6 Reliability: rate limits, retries with backoff, idempotent tools, durable execution for long-running agents
- 21.7 Guardrails in production: input/output classifiers, policy enforcement, PII filters
- 21.8 Data flywheels: logging → labeling → fine-tuning → evaluation
- 21.9 Organizational practice: model upgrades, prompt versioning, incident response

**Key readings**
- Kwon et al., 2023 — *Efficient Memory Management for LLM Serving with PagedAttention (vLLM)*
- Leviathan et al., 2023 — *Fast Inference from Transformers via Speculative Decoding*
- Chen, Zaharia & Zou, 2023 — *FrugalGPT: How to Use LLMs While Reducing Cost and Improving Performance*
- Sculley et al., 2015 — *Hidden Technical Debt in Machine Learning Systems*

**Lab 21 — Production Hardening at Scale** · *Shared assets:* load-test scenarios, shared OpenAPI specification, CI template

Your FastAPI and Spring Boot services have been containerized and deployable since Week 0; this lab hardens them for real production traffic.

| Step | Python track | Java track |
|---|---|---|
| 1. Contract testing | Fuzz the FastAPI service against the shared OpenAPI spec (e.g., Schemathesis) | Fuzz the Spring Boot service against the same spec |
| 2. Streaming | Server-sent events | Server-sent events (Spring WebFlux or MVC `SseEmitter`) |
| 3. Caching | Prompt caching + semantic cache (Redis) | Same, with a Redis Java client |
| 4. Resilience | Retries with backoff (tenacity), timeouts, circuit breaker | Resilience4j retries, timeouts, circuit breaker, bulkheads |
| 5. Durable agents | Temporal Python SDK for long-running agent workflows | Temporal Java SDK for the same workflows |
| 6. Observability | OpenTelemetry Python: one span per LLM and tool call | OpenTelemetry Java agent + Micrometer metrics |
| 7. Image hardening | Slim multi-stage image, non-root user, vulnerability scanning | Layered jar or buildpacks, non-root user, vulnerability scanning; optional GraalVM native image for fast start-up |
| 8. CI evaluation gate | GitHub Actions runs the Lab 9 harness on every pull request | Same workflow, Gradle/Maven job |
| 9. Load test | Locust or k6 | Gatling or k6 |
| 10. Production deploy | Deploy to a cloud container platform or Kubernetes with readiness/liveness probes, autoscaling, and rolling updates | Same, using Spring Boot Actuator health groups for the probes |

**Service contract (both tracks, in `shared/openapi.yaml`):** All earlier endpoints, hardened. Final production deployment with autoscaling, dashboards, and alerts.

**Exercises**
- *Python:* Add a model cascade (small model first, escalate when uncertain) and measure $/query vs quality.
- *Java:* Tune the JVM (heap, GC, virtual-thread pinning checks) and report the effect on p95 latency.
- *Cross-language:* Run both services against the same load test and dashboard; compare p50/p95 latency, throughput, memory, and $/query, and write a one-page recommendation on which stack to use for what.

---

## Module 22 — Research Methodology & Frontiers

**Objectives:** Prepare students to contribute original research.

**Topics**
- 22.1 Reading papers critically: claims, evidence, baselines, ablations, threats to validity
- 22.2 Formulating research questions and falsifiable hypotheses
- 22.3 Experimental design: controls, matched compute, ablations, seeds, statistical tests, effect sizes
- 22.4 Negative results, reproducibility, and artifact release
- 22.5 Writing: structure of an ML paper, figures, related work, limitations section
- 22.6 Peer review: writing and responding to reviews
- 22.7 **Open problems**: faithful attribution; retrieval for reasoning; long-horizon agent reliability; learning from deployment; agent self-verification; secure-by-design agents; efficient memory; evaluation validity; theory of in-context retrieval; agent economics

**Key readings**
- Lipton & Steinhardt, 2019 — *Troubling Trends in Machine Learning Scholarship*
- Dodge et al., 2019 — *Show Your Work: Improved Reporting of Experimental Results*
- Pineau et al., 2021 — *Improving Reproducibility in Machine Learning Research (NeurIPS Reproducibility Program)*

**Workshop — Reproducible research in two languages**

| Step | Python track | Java track |
|---|---|---|
| 1. Pin the environment | `uv.lock` / `requirements.txt` with exact versions; Docker image | Maven/Gradle lockfile or dependency versions pinned; Docker image |
| 2. Configuration | Typed experiment configs (Pydantic / Hydra) | Typed experiment configs (records loaded from YAML/JSON) |
| 3. Experiment tracking | MLflow or W&B Python client | MLflow REST API or the W&B integration from Java |
| 4. Artifact release | Package + scripts that regenerate every table and figure | Same; publish runnable JAR + scripts |

**Exercise:** Swap capstone repositories with another team; each team must reproduce one headline number from the other team's code in its primary language.

**Seminar:** Mock program committee — students review each other's capstone drafts using a NeurIPS/ACL-style review form.

---

# Capstone Research Project

**Goal:** Produce an original, rigorous contribution to RAG and/or agent research, written as an
8-page conference-style paper (ACL / NeurIPS format) with released code.

**Language requirement:** The research experiments may use either language. The final system
must include at least one substantial component in the *other* language (e.g., Python
experiments with a Java production service, or a Java system with a Python training or analysis
component), connected through a documented interface (MCP, A2A, REST/gRPC, or ONNX).

**Example project directions**
1. A new chunking or contextualization method with controlled ablations across ≥3 corpora
2. Calibrated abstention in RAG: knowing when the retrieved evidence is insufficient
3. Measuring and mitigating indirect prompt injection in agentic RAG
4. Cost-optimal routing between closed-book, RAG, and agentic search
5. Memory consolidation policies for long-horizon personal assistants
6. RL-trained search agents with process-level rewards
7. Validity audit of a popular agent benchmark (grader errors, shortcuts, contamination)
8. Multi-agent vs single-agent at matched compute: when does decomposition help?
9. GraphRAG vs hierarchical summarization for global sensemaking queries
10. Faithfulness of reasoning traces in tool-using agents

**Milestones**

| Week | Deliverable | Weight (of capstone) |
|---|---|---|
| 5 | Proposal (2 pages): question, hypothesis, related work, plan, risks | 10% |
| 9 | Baseline reproduction + evaluation harness | 15% |
| 13 | Draft paper with main results | 20% |
| 15 | Peer review (two reviews written) | 10% |
| 16 | Final paper + code release + 15-min defense | 45% |

**Evaluation rubric:** Novelty (20%) · Technical soundness (25%) · Experimental rigor & statistics (25%) · Clarity of writing (15%) · Reproducibility of artifacts (15%)

---

# Assessment & Grading

| Component | Weight |
|---|---|
| Labs — primary language track (best 18 of 21, auto-graded + written analysis) | 22% |
| Labs — secondary language track + cross-language exercises | 13% |
| Paper seminars (presentations + critical reviews) | 10% |
| Midterm exam (Parts I–II: theory, derivations, system design; code questions in Python *and* Java) | 15% |
| Capstone research project | 35% |
| Participation (discussions, peer review quality) | 5% |

**Language tracks:** Each student picks a **primary track** (Python or Java) and completes every
lab in it. In the **secondary track**, students complete all cross-language exercises plus full
implementations of five core labs: **Lab 3** (search engine), **Lab 5** (naive RAG),
**Lab 11** (ReAct agent), **Lab 12** (MCP), and **Lab 21** (deployment). Labs 10 and 18 are
split by design, so both halves are required of everyone.

**Lab report standard:** Every lab report must contain a hypothesis, setup, results table with
confidence intervals, at least one ablation, an error analysis of ≥20 failure cases, a
limitations paragraph, and a short **Python vs Java comparison** (correctness parity,
performance, and developer effort).

**Code standard:** Every submission meets the [Definition of Done](#definition-of-done-for-every-lab):
it starts with `docker compose up`, implements the lab's shared OpenAPI contract (FastAPI /
Spring Boot), and passes all tests in CI. Python code also passes `ruff`; Java code passes
`mvn verify` / `gradle check`. **A lab that does not build and run in Docker is not graded.**

---

# 16-Week Schedule

| Week | Modules | Lecture focus | Lab | Milestone |
|---|---|---|---|---|
| 0 | 0 | Math refresher; Python & Java bootcamp; Docker & CI | FastAPI and Spring Boot hello services in Docker, tested in CI, deployed once | Choose primary track |
| 1 | 1 | LLM foundations | Lab 1 mini-GPT | — |
| 2 | 2 | Embeddings & contrastive learning | Lab 2 | — |
| 3 | 3 | Information retrieval | Lab 3 BM25 vs dense | — |
| 4 | 4, 5 | ANN search; RAG fundamentals | Labs 4–5 | — |
| 5 | 6 | Ingestion & chunking | Lab 6 | Capstone proposal |
| 6 | 7 | Advanced retrieval | Lab 7 | Seminar 1 |
| 7 | 8 | Advanced RAG architectures | Lab 8 | Seminar 2 |
| 8 | 9, 10 | RAG evaluation; training RAG | Labs 9–10 | **Midterm** |
| 9 | 11, 12 | Agent foundations; tool use & MCP | Labs 11–12 | Baseline reproduction |
| 10 | 13 | Reasoning & planning | Lab 13 | Seminar 3 |
| 11 | 14, 15 | Memory; agentic RAG & deep research | Labs 14–15 | — |
| 12 | 16, 17 | Multi-agent; computer-use & SWE agents | Labs 16–17 | Seminar 4 |
| 13 | 18 | RL & fine-tuning for agents | Lab 18 | Draft paper |
| 14 | 19, 20 | Agent evaluation; safety & security | Labs 19–20 | — |
| 15 | 21, 22 | Production LLMOps; research methodology | Lab 21 | Peer reviews |
| 16 | — | Capstone defenses | — | **Final paper + defense** |

---

# Core Textbooks & Reference Material

**Textbooks**
- Jurafsky & Martin — *Speech and Language Processing* (3rd ed. draft)
- Manning, Raghavan & Schütze — *Introduction to Information Retrieval*
- Russell & Norvig — *Artificial Intelligence: A Modern Approach* (4th ed.)
- Sutton & Barto — *Reinforcement Learning: An Introduction* (2nd ed.)
- Wooldridge — *An Introduction to MultiAgent Systems* (2nd ed.)

**Surveys (living references)**
- Gao et al. — *Retrieval-Augmented Generation for Large Language Models: A Survey*
- Wang et al. — *A Survey on Large Language Model based Autonomous Agents*
- Xi et al. — *The Rise and Potential of Large Language Model Based Agents: A Survey*

**Primary venues to follow:** ACL / EMNLP / NAACL, NeurIPS, ICML, ICLR, SIGIR, CIKM, WSDM, COLM, arXiv (cs.CL, cs.IR, cs.AI)

---

# Lab Environment & Tooling

The full Python ↔ Java library map is in [Section 5](#ecosystem-map). Baseline requirements:

| Category | Python track | Java track |
|---|---|---|
| Runtime, build & service | Python 3.11+, uv, **FastAPI** | JDK 21+ (LTS), Maven or Gradle, **Spring Boot 4 + Spring AI 2** |
| Containers | Docker Engine / Docker Desktop with Compose; NVIDIA Container Toolkit for GPU labs | Same |
| IDE | VS Code or PyCharm, Jupyter | IntelliJ IDEA or VS Code (Java extensions), JShell |
| Shared services (Docker Compose) | PostgreSQL + pgvector, Qdrant, OpenSearch, Redis, Neo4j, Jaeger (tracing) | Same services — both tracks use one shared `docker-compose.yml` |
| LLM access | Commercial LLM APIs; open-weight models served with vLLM / Ollama (OpenAI-compatible HTTP) | Same endpoints, called from Java |
| Shared data formats | JSONL (corpora, predictions, trajectories), TREC run files, CSV metrics, ONNX models | Same |
| CI/CD | GitHub Actions: ruff, pytest, image build, container acceptance tests, eval gate, deploy | GitHub Actions: Maven/Gradle build, JUnit + Testcontainers, image build, container acceptance tests, eval gate, deploy |

**Compute:** Labs are designed to run on a single 24 GB GPU or free-tier cloud notebooks; capstones may request additional credits.

---

# Course Policies

- **Reproducibility:** All lab and project code must be committed to Git with pinned dependencies (Python lockfile; pinned Maven/Gradle versions) and a `README` describing how to reproduce every reported number in each language.
- **Repository layout:** Each lab lives in `modules/NN-name/` with `python/` (FastAPI app + Dockerfile), `java/` (Spring Boot app + Dockerfile), `shared/` (OpenAPI spec, datasets, acceptance tests), and a `compose.yaml`.
- **Dockerized from day one:** No code is accepted that cannot be built, started, and tested in a container.
- **AI-assistant use:** Permitted for coding with disclosure; all analysis, writing, and claims are the student's responsibility. Undisclosed generated text in reports is an integrity violation.
- **Data ethics:** Use only datasets with appropriate licenses; never place personal data in prompts sent to third-party services without consent; follow responsible-disclosure norms for any security findings.
- **Collaboration:** Labs individual; capstones in teams of 1–3 with a contribution statement.

---

*Version 1.2 — Outline with parallel Python (FastAPI) and Java (Spring Boot + Spring AI) tracks, Dockerized and tested from day one. Detailed lecture notes, slides, lab notebooks / Java projects, and problem sets will be developed per module in subsequent iterations.*
