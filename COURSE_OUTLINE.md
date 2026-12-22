# Retrieval-Augmented Generation & AI Agents
## A Graduate / Research-Scientist-Level Course

> **Course code (suggested):** CS-7xx · **Level:** Advanced graduate / professional research
> **Duration:** 16 weeks (≈ 3 h lecture + 3 h lab per week) · **Format:** Lectures, paper seminars, labs, research project

---

## Table of Contents

1. [Course Overview](#1-course-overview)
2. [Prerequisites](#2-prerequisites)
3. [Learning Outcomes](#3-learning-outcomes)
4. [Course Structure at a Glance](#4-course-structure-at-a-glance)
5. [Part I — Foundations](#part-i--foundations)
6. [Part II — Retrieval-Augmented Generation](#part-ii--retrieval-augmented-generation)
7. [Part III — AI Agents](#part-iii--ai-agents)
8. [Part IV — Rigor, Safety & Production](#part-iv--rigor-safety--production)
9. [Capstone Research Project](#capstone-research-project)
10. [Assessment & Grading](#assessment--grading)
11. [16-Week Schedule](#16-week-schedule)
12. [Core Textbooks & Reference Material](#core-textbooks--reference-material)
13. [Lab Environment & Tooling](#lab-environment--tooling)
14. [Course Policies](#course-policies)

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

---

## 2. Prerequisites

| Area | Expected level |
|---|---|
| Programming | Fluent Python; comfortable with async code, typing, testing, Git |
| Machine learning | Supervised learning, loss functions, optimization (SGD/Adam), overfitting, regularization |
| Deep learning | PyTorch; MLPs, backprop, attention basics |
| Mathematics | Linear algebra (vector spaces, SVD, norms), probability & statistics (Bayes, MLE, hypothesis tests), basic information theory |
| NLP (recommended) | Tokenization, language modeling, sequence-to-sequence models |

**Module 0 (self-study, Week 0):** Refresher pack — linear algebra for embeddings, probability for
IR, PyTorch crash course, statistics for experiments (confidence intervals, bootstrap, paired tests).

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

---

## 4. Course Structure at a Glance

| Part | Modules | Theme |
|---|---|---|
| **I. Foundations** | 1 – 4 | LLMs, embeddings, information retrieval, vector search |
| **II. RAG** | 5 – 10 | Pipelines, ingestion, advanced retrieval, architectures, evaluation, training |
| **III. Agents** | 11 – 18 | Agent theory, tool use, reasoning/planning, memory, agentic RAG, multi-agent, computer-use, RL for agents |
| **IV. Rigor, Safety & Production** | 19 – 22 | Agent evaluation, security & alignment, LLMOps, research methodology |
| **Capstone** | — | Original research project + paper + defense |

Each module contains: **Learning objectives · Topics · Key readings · Lab · Discussion questions**.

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

**Lab 1:** Implement a mini-GPT in PyTorch; train on a small corpus; measure perplexity; experiment with decoding strategies; probe hallucination on out-of-distribution factual questions.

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

**Lab 2:** Train a bi-encoder with InfoNCE from a pretrained encoder; compare in-batch vs hard negatives; visualize embedding space (UMAP); evaluate on a BEIR subset.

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

**Lab 3:** Build an inverted index and BM25 from scratch; compare against a dense retriever and a cross-encoder reranker on MS MARCO / BEIR; compute nDCG@10 and Recall@100 with paired significance tests.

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

**Lab 4:** Implement HNSW (simplified) and PQ from scratch; benchmark against FAISS; plot recall@10 vs latency vs memory; study the effect of filtering on recall.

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

**Lab 5:** Build a naive RAG system end-to-end with no framework (your BM25 + your embeddings + an LLM API); add citations; measure answer accuracy vs closed-book baseline on Natural Questions.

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

**Lab 6:** Build an ingestion pipeline for a messy corpus (PDFs with tables); run a controlled ablation of 5 chunking strategies × 2 chunk sizes; report retrieval recall and answer quality with confidence intervals.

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

**Lab 7:** Extend Lab 5 with hybrid search + RRF + reranker + query rewriting; evaluate on HotpotQA (multi-hop); perform a full ablation table showing each component's marginal contribution.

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

**Lab 8:** Reproduce one architecture (Self-RAG-style critique, CRAG, RAPTOR, or GraphRAG) on a shared corpus; compare against your Lab 7 system on local *and* global (sensemaking) questions.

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

**Lab 9:** Build an evaluation harness: 200-item domain test set (with unanswerable items), an LLM judge validated against 50 human labels (report κ), and a statistical comparison of three RAG variants.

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

**Lab 10:** Generate synthetic queries for your corpus, fine-tune an embedding model with mined hard negatives, and quantify the gain; LoRA-fine-tune a small generator with RAFT-style data and measure faithfulness.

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

**Lab 11:** Implement a ReAct agent from scratch (no framework) with a calculator, search, and Python tool; log full trajectories; compare against chain-of-thought-only on a multi-step QA set.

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

**Lab 12:** Build an MCP server exposing your RAG index and two domain tools; connect it to an agent; study how tool-description quality affects tool-selection accuracy (controlled experiment).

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

**Lab 13:** Implement self-consistency, ToT (BFS), and Reflexion on a puzzle/planning benchmark; plot accuracy vs compute (tokens) to characterize the test-time scaling curve of each method.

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

**Lab 14:** Add episodic + semantic memory to your Lab 11 agent; run a 50-session simulated user study; measure recall accuracy, contradiction rate, and token cost under three memory policies.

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

**Lab 15:** Build a deep-research agent (planner + parallel searcher sub-agents + synthesizer + citation verifier); evaluate factual precision of generated reports against your static RAG system from Module 8.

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

**Lab 16:** Compare single-agent, orchestrator–worker, and debate configurations on the same task suite at matched token budgets; annotate failures using the MAS failure taxonomy.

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

**Lab 17:** Build a coding agent in a Docker sandbox that resolves issues from a SWE-bench-Lite subset; experiment with agent–computer interface design (file viewer, search, edit tools) and measure resolve rate.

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

**Lab 18:** Fine-tune a small open model on successful agent trajectories (behavior cloning), then apply GRPO with a verifiable reward on a tool-use task; compare against prompting baselines; inspect for reward hacking.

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

**Lab 19:** Re-evaluate two of your agents on τ-bench-style tasks with k=8 trials each; report pass@1, pass^k, cost, and bootstrap CIs; write a one-page "evaluation card."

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

**Lab 20:** Red-team your Lab 15 agent with indirect injections planted in the corpus; implement two defenses; measure attack success rate vs utility degradation.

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

**Lab 21:** Deploy your RAG agent as a containerized API with tracing, caching, a CI evaluation gate, and a cost dashboard; load-test and report p50/p95 latency and $/query.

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

**Seminar:** Mock program committee — students review each other's capstone drafts using a NeurIPS/ACL-style review form.

---

# Capstone Research Project

**Goal:** Produce an original, rigorous contribution to RAG and/or agent research, written as an
8-page conference-style paper (ACL / NeurIPS format) with released code.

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
| Labs (best 18 of 21, auto-graded + written analysis) | 30% |
| Paper seminars (presentations + critical reviews) | 10% |
| Midterm exam (Parts I–II: theory, derivations, system design) | 15% |
| Capstone research project | 40% |
| Participation (discussions, peer review quality) | 5% |

**Lab report standard:** Every lab report must contain a hypothesis, setup, results table with
confidence intervals, at least one ablation, an error analysis of ≥20 failure cases, and a
limitations paragraph.

---

# 16-Week Schedule

| Week | Modules | Lecture focus | Lab | Milestone |
|---|---|---|---|---|
| 0 | 0 | Refresher (self-study) | Environment setup | — |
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

| Category | Tools (taught after from-scratch implementations) |
|---|---|
| Core | Python 3.11+, PyTorch, Hugging Face Transformers / Datasets, Jupyter |
| Retrieval | rank_bm25 / Pyserini, FAISS, a vector database (e.g., Qdrant, Weaviate, pgvector, Milvus) |
| Embeddings & rerankers | sentence-transformers, open embedding & cross-encoder models |
| LLM access | Commercial LLM APIs and open-weight models served via vLLM / Ollama |
| Agent frameworks (survey, comparative) | LangGraph, LlamaIndex, DSPy, AutoGen, vendor agent SDKs, MCP SDKs |
| Evaluation | RAGAS, custom harnesses, pytest, bootstrap statistics (scipy / numpy) |
| Training | PEFT (LoRA/QLoRA), TRL (SFT, DPO, GRPO), accelerate |
| Ops | Docker, OpenTelemetry-compatible tracing, CI (GitHub Actions), experiment tracking (e.g., MLflow, W&B) |

**Compute:** Labs are designed to run on a single 24 GB GPU or free-tier cloud notebooks; capstones may request additional credits.

---

# Course Policies

- **Reproducibility:** All lab and project code must be committed to Git with pinned dependencies and a `README` describing how to reproduce every reported number.
- **AI-assistant use:** Permitted for coding with disclosure; all analysis, writing, and claims are the student's responsibility. Undisclosed generated text in reports is an integrity violation.
- **Data ethics:** Use only datasets with appropriate licenses; never place personal data in prompts sent to third-party services without consent; follow responsible-disclosure norms for any security findings.
- **Collaboration:** Labs individual; capstones in teams of 1–3 with a contribution statement.

---

*Version 1.0 — Outline. Detailed lecture notes, slides, lab notebooks, and problem sets will be developed per module in subsequent iterations.*
