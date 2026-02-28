# PIX Antifraud Platform (Kotlin, Event-Driven)

A production-style portfolio project for real-time PIX fraud prevention.  
This platform ingests payment events, computes behavioral risk features, produces explainable risk decisions, and persists auditable outcomes for compliance and manual investigation workflows.

## Why This Project

- Solves a real market problem: instant-payment fraud detection.
- Demonstrates modern backend engineering with event-driven architecture.
- Showcases reliability patterns expected from advanced junior/mid-level engineers.

## Tech Stack

- Kotlin 2.1 + Spring Boot 3.4
- Apache Kafka (event backbone)
- Redis (short-window counters and idempotency keys)
- PostgreSQL (decisions, audit trail, and fraud cases)
- Spring Actuator (`health`, `info`, `prometheus`)
- k6 for performance/load validation

## Services

- `ingestion-service` (`:8081`): receives transaction requests and publishes input events.
- `feature-service` (`:8082`): computes fraud-related behavioral features.
- `risk-engine-service` (`:8083`): applies explainable rules and outputs decision + reason codes.
- `decision-api` (`:8084`): synchronous API to query final decisions.
- `audit-service` (`:8085`): immutable audit records for compliance.
- `case-management-service` (`:8086`): opens manual review cases for `REVIEW` decisions.

## Event Topics

- `antifraud.transaction.requested.v1`
- `antifraud.feature.calculated.v1`
- `antifraud.risk.decision.v1`
- Dead-letter convention: `<topic>.dlq`

## Run Locally

1. Start infrastructure:
   - `docker compose up -d`
2. Start services (separate terminals):
   - `./gradlew :ingestion-service:bootRun`
   - `./gradlew :feature-service:bootRun`
   - `./gradlew :risk-engine-service:bootRun`
   - `./gradlew :decision-api:bootRun`
   - `./gradlew :audit-service:bootRun`
   - `./gradlew :case-management-service:bootRun`

## Main Flow

1. `ingestion-service` receives `TransactionRequestedEvent`.
2. `feature-service` enriches data into `FeatureCalculatedEvent`.
3. `risk-engine-service` computes score and publishes `RiskDecisionEvent`.
4. Downstream consumers persist and expose outcomes:
   - `decision-api` (query),
   - `audit-service` (compliance),
   - `case-management-service` (manual operations).

## Testing

- Unit and integration tests via Gradle.
- Contract checks against event schemas.
- Load test script: `tests/load/risk-engine-load.js`.

## Security Notes

- `decision-api` supports OAuth2/JWT mode using `security.auth-enabled=true`.
- Future hardening path: mTLS between services, secret rotation, and encrypted persistence in managed environments.

## Architecture Details

See `docs/architecture.md` for a full architecture and project deep dive.
