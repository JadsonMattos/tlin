# Architecture and Project Deep Dive

## Project Goal

The platform addresses a real-world fintech challenge: detecting and handling fraudulent PIX transactions with low latency, explainability, and operational reliability.

Core objectives:

- Evaluate transaction risk in near real time.
- Return actionable decisions (`APPROVE`, `REVIEW`, `BLOCK`).
- Keep a complete compliance-grade audit trail.
- Support manual investigation for suspicious cases.

## High-Level Architecture

```mermaid
flowchart LR
  paymentGateway[PaymentGateway] -->|transactionRequested| ingestionService[ingestion-service]
  ingestionService -->|publish| topicTxRequested[antifraud.transaction.requested.v1]
  topicTxRequested --> featureService[feature-service]
  featureService -->|publish| topicFeatureCalculated[antifraud.feature.calculated.v1]
  topicFeatureCalculated --> riskEngine[risk-engine-service]
  riskEngine -->|publish| topicRiskDecision[antifraud.risk.decision.v1]
  topicRiskDecision --> decisionApi[decision-api]
  topicRiskDecision --> auditService[audit-service]
  topicRiskDecision --> caseManagement[case-management-service]
  featureService --> redis[(Redis)]
  decisionApi --> postgres[(PostgreSQL)]
  auditService --> postgres
  caseManagement --> postgres
```

## Domain Boundaries

- **Ingestion context**: validates and accepts transaction requests, then emits canonical input events.
- **Feature context**: computes risk-related behavioral signals (velocity windows, device novelty, amount deviation).
- **Decision context**: applies explainable scoring rules and returns explicit reason codes.
- **Compliance context**: stores immutable decision evidence and supports downstream audit requirements.
- **Operations context**: opens and tracks manual review cases when risk is uncertain.

## Service Responsibilities

- **`ingestion-service`**
  - API entry point for transaction ingestion.
  - Publishes `TransactionRequestedEvent`.
- **`feature-service`**
  - Consumes ingestion events.
  - Builds risk features with Redis-backed short-lived counters.
  - Publishes `FeatureCalculatedEvent`.
- **`risk-engine-service`**
  - Consumes calculated features.
  - Computes score using deterministic, explainable rules.
  - Publishes `RiskDecisionEvent`.
- **`decision-api`**
  - Stores decisions in PostgreSQL.
  - Exposes query API for transaction outcome lookup.
- **`audit-service`**
  - Persists serialized decision payloads for forensic and compliance workflows.
- **`case-management-service`**
  - Creates manual review cases for `REVIEW` outcomes.

## Event Contracts and Versioning

Contract definitions are maintained in:

- `shared-contracts/src/main/kotlin/.../Events.kt` (typed models)
- `docs/events/*.schema.json` (JSON schemas)

Versioned topic names (suffix `.v1`) and schema files provide forward-compatible evolution.  
Any new event should preserve backwards compatibility or be promoted to a new version.

## Data and Storage Strategy

- **Redis**
  - Time-window counters for feature computation.
  - Idempotency keys to avoid double-processing.
- **PostgreSQL**
  - Risk decisions (`decision-api`).
  - Audit entries (`audit-service`).
  - Fraud case records (`case-management-service`).

This separation balances low-latency feature retrieval with durable, queryable business records.

## Reliability and Failure Handling

- Idempotency by `transactionId` in risk processing.
- Retry with backoff for transient failures.
- Dead-letter routing for poison messages (`<topic>.dlq`).
- Circuit breaker fallback in the risk engine to avoid hard failures under degraded dependencies.

These controls prevent silent data loss and improve incident recoverability.

## Non-Functional Targets

- Decision latency: p95 under 200ms for synchronous scoring paths.
- Availability target: 99.9% for decision query service.
- Explainability: every non-trivial decision must include reason codes.
- Observability: actuator endpoints and Prometheus-compatible metrics exposure.

## Security Model (Current + Next)

Current baseline:

- Optional JWT resource-server mode in `decision-api`.
- Service-level separation of concerns and bounded responsibilities.

Recommended next hardening steps:

- Enforce OAuth2/JWT across all externally accessible APIs.
- Add mTLS for service-to-service communication.
- Add secret rotation and centralized key management.
- Extend data governance controls aligned with LGPD requirements.

## Portfolio Talking Points

When presenting this project, highlight:

- Real market relevance (instant payment fraud).
- Event-driven decomposition with clear domain boundaries.
- Explainable fraud scoring instead of opaque black-box output.
- Reliability patterns expected in production systems.
- End-to-end flow from ingestion to compliance/audit operations.
