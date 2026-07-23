# Change Service

`change-service` is the Change Management microservice for the AlterX platform. It owns the lifecycle of a Change from draft creation through team review, outsourcing handoff, scheduling confirmation, execution, and completion.

The service is built with Spring Boot 3, PostgreSQL, Kafka, Keycloak JWT security, and a hexagonal architecture. The core domain is kept framework-free; Spring, persistence, messaging, storage, and web concerns live in adapters.

## What This Service Handles

- Create and update Changes owned by a ChangeLead.
- Add, update, and remove Actions inside a Change.
- Upload and remove Change attachments.
- Assign Actions to TeamLeads.
- Record TeamLead review decisions.
- Submit approved Changes to outsourcing review.
- Consume Outsourcing Manager decisions from Kafka.
- Consume scheduling and execution events from scheduler-service.
- Mark Actions as done and complete a Change.
- Publish integration events through a transactional outbox.
- Protect Kafka consumers with idempotency records.

## Architecture

The code follows a hexagonal structure:

```text
domain      business rules, aggregate, value objects, domain events
application command/query handlers and ports
adapter     web, messaging, persistence, storage, security, scheduling
config      Spring configuration for infrastructure wiring
```

Important boundaries:

- `change/domain`, `outbox/domain`, and `seedwork/domain` stay independent from Spring.
- `application` code depends on ports, not adapter implementations.
- JPA, Kafka, object storage, HTTP, scheduling, and security are adapter concerns.

## Main Patterns

- Aggregate root: `Change`
- Transactional Outbox for reliable integration events
- Idempotent Consumer for retry-safe Kafka listeners
- Flyway migrations for database schema ownership
- Keycloak JWT resource-server security
- ShedLock-backed scheduled jobs
- Testcontainers for PostgreSQL-backed adapter tests

## Requirements

- Java 21
- Docker and Docker Compose for the shared platform stack
- Maven Wrapper from this repository

The Maven Wrapper is included, so you do not need a system Maven installation.

## Local Setup

Create your local environment file:

```bash
cp .env.example .env
```

Fill in the placeholder values in `.env`. `application-local.yml` is tracked
and contains only local defaults and environment-variable references; it never
contains a credential.

Start the shared local platform dependencies from the platform repository:

```bash
cd ../alterx-platform/local
cp .env.example .env
docker compose up -d
```

Prometheus and Grafana are optional because they consume additional memory:

```bash
docker compose --profile observability up -d
```

Run the service:

```bash
set -a
source .env
set +a
./mvnw spring-boot:run
```

The platform stack and this service have separate `.env` files. Docker Compose
reads the platform file automatically, while Spring Boot and IntelliJ need this
service's variables exported or configured in the run configuration.

By default the service expects:

- PostgreSQL on `localhost:5432`
- Kafka on `localhost:9092`
- Keycloak realm `alterx` on `localhost:8081`
- S3-compatible object storage on `localhost:9000` for local attachment storage. Kubernetes receives
  OCI Object Storage endpoint and credentials through its production secret
  injection path.

Runtime integration endpoints are configured through environment variables:

- `KC_ISSUER_URI`: OIDC issuer used to validate JWTs, for example `http://localhost:8081/realms/alterx` locally or `https://auth.alterx.duckdns.org/realms/alterx` in Kubernetes.
- `KAFKA_BOOTSTRAP_SERVERS`: Kafka bootstrap address, for example `localhost:9092` locally or `alterx-kafka.data.svc.cluster.local:9092` in Kubernetes.
- `OBJECT_STORAGE_ENDPOINT`, `OBJECT_STORAGE_ACCESS_KEY`, `OBJECT_STORAGE_SECRET_KEY`, and `OBJECT_STORAGE_BUCKET_NAME`: the S3-compatible attachment store. Use local MinIO credentials in development; OCI values belong only in the production secret-injection path.

All resource services must validate tokens from the same Keycloak issuer.

## Tests

Run the unit and adapter test suite:

```bash
./mvnw test
```

Run the full verification lifecycle, including integration tests:

```bash
./mvnw verify
```

Run quality checks with coverage:

```bash
./mvnw -Pquality verify
```

Run the fast local security scan used by CI:

```bash
./scripts/semgrep.sh
```

Run mutation testing for the configured target package:

```bash
./mvnw -Pmutation test
```

Some tests use Testcontainers and require Docker access.

## API And Operations

When the service is running:

- OpenAPI UI: `http://localhost:8080/swagger-ui.html`
- Health: `http://localhost:8080/actuator/health`
- Prometheus metrics: `http://localhost:8080/actuator/prometheus`

Swagger and metrics are private by default. Use the `PUBLIC_API_DOCS` and `PUBLIC_METRICS` environment variables only for trusted local or gateway-protected environments.

## Kafka Topics

Produced topics include:

- `change.created.v1`
- `change.team-review-started.v1`
- `change.action.team-lead-assigned.v1`
- `change.action.team-lead-decision-recorded.v1`
- `change.submitted-for-outsourcing-review.v1`
- `change.scheduled.v1`
- `change.execution-started.v1`
- `change.completed.v1`
- `change.cancelled.v1`
- `change.deleted.v1`
- `change.restored.v1`

Consumed topics include:

- `review.outsourcing-decision-recorded.v1`
- `scheduler.schedule-confirmed.v1`
- `scheduler.execution-started.v1`

## Database

The tracked Flyway migrations are:

```text
V1__core_domain_schema.sql
V2__infrastructure_schema.sql
V3__performance_indexes.sql
```

Local-only migrations or experiments should remain untracked unless they are intentionally part of the shared schema.

## Repository Hygiene

Do not commit:

- `.env`
- `target/`
- IDE metadata
- logs
- local notes or scratch files

Before pushing:

```bash
git status
./mvnw test
```

## Maintainer

SAADEN Yassin
