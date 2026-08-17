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

Create a local environment file from the committed template:

```bash
cp .env.example .env
```

Fill in the placeholder values in `.env`; it is ignored and must never be
committed. Keep development credentials distinct from the platform repository's
`.env` and from production secret stores.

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

Run the service with the local Spring profile:

```bash
set -a
source .env
set +a
SPRING_PROFILES_ACTIVE=local ./mvnw spring-boot:run
```

The platform stack and this service have separate `.env` files. Docker Compose
reads the platform file automatically. Spring Boot requires this service's
variables in the process environment or an IDE run configuration, and the
`local` profile must be selected explicitly in IntelliJ.

By default the service expects:

- PostgreSQL on `localhost:5432`
- Kafka on `localhost:9092`
- Keycloak realm `alterx` on `localhost:8081`
- S3-compatible object storage on `localhost:9000` for local attachment storage. Kubernetes receives
  OCI Object Storage endpoint and credentials through its production secret
  injection path.

Runtime integration endpoints are configured through environment variables:

- `KC_ISSUER_URI`: OIDC issuer used to validate JWTs, for example `http://localhost:8081/realms/alterx` locally or `https://auth.alterx.duckdns.org/realms/alterx` in Kubernetes.
- `KEYCLOAK_ISSUER_URI`: issuer used by the OAuth2 client-credentials token endpoint. Set it to the same realm issuer as `KC_ISSUER_URI` unless the identity topology deliberately differs.
- `KC_CHANGE_SERVCIE_ID` and `KC_CHANGE_SERVICE_SECRET`: Change Service confidential-client credentials used only for service-to-service calls. The `SERVCIE` spelling reflects the current application configuration and must match it until that configuration is deliberately renamed.
- `KAFKA_BOOTSTRAP_SERVERS`: Kafka bootstrap address, for example `localhost:9092` locally or `alterx-kafka.data.svc.cluster.local:9092` in Kubernetes.
- `OBJECT_STORAGE_ENDPOINT`, `OBJECT_STORAGE_ACCESS_KEY`, `OBJECT_STORAGE_SECRET_KEY`, and `OBJECT_STORAGE_BUCKET_NAME`: the S3-compatible attachment store. Use local MinIO credentials in development; OCI values belong only in the production secret-injection path.
- `USER_SERVICE_URL`: User Service base URL. Used for TeamLead access-context checks.
- `ORG_SERVICE_URL`: Org Service base URL. Used to validate a submitted client campus before a Change is created.

All resource services must validate tokens from the same Keycloak issuer.

Do not place database passwords, OAuth client secrets, object-storage keys, or
Kafka TLS material in the repository, logs, request payloads, or OpenAPI
examples. Production values are injected through the deployment secret
mechanism, not copied from a developer `.env` file.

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

### Read API Contract

The public read API follows the Change aggregate hierarchy. Collection reads
return paginated summaries with database-computed counts; child collections are
loaded through their parent rather than through global Action or review
assignment searches.

```text
GET /api/v1/changes
GET /api/v1/changes/{changeId}
GET /api/v1/changes/by-key/{key}
GET /api/v1/changes/{changeId}/actions
GET /api/v1/changes/{changeId}/actions/{actionId}
GET /api/v1/changes/{changeId}/actions/{actionId}/review-assignments
GET /api/v1/changes/{changeId}/attachments
```

`GET /api/v1/changes` accepts Change filters, pagination, and sorting
parameters. `GET /api/v1/changes/{changeId}/actions` accepts Action filters
such as `status`, `titleContains`, `hasPendingAssignment`, `createdAfter`, and
`createdBefore`. Review-assignment filtering is scoped to one Action and
accepts `teamLeadId`, `isPending`, `decision`, and timestamp filters. The
OpenAPI document is the authoritative field-level contract.

`GET /api/v1/changes/{changeId}` and `GET /api/v1/changes/by-key/{key}` return
the Change's core fields plus `actionCount` and `attachmentCount`; they do not
embed child collections. This keeps detail reads bounded. Fetch child data only
when the screen needs it through the nested routes above. Attachment list
responses expose metadata only, never an object-storage path or file bytes.

### Read Access Rules

The service derives read access from the authenticated JWT and never trusts a
frontend-supplied caller identity or campus. A ChangeLead sees Changes they
created. An Outsourcing Manager sees a Change only when the JWT `campus_id`
matches that Change's `clientCampusId`. A Change Manager sees a Change only
when the JWT `campus_id` matches that Change's `ownerCampusId`. A TeamLead sees
a Change only while they hold a current, non-superseded assignment on one of
its Actions. Nested Action, review-assignment, and attachment routes authorize
the parent Change before returning child data.

`GET /api/v1/changes/my` is intentionally absent. Use `GET /api/v1/changes`;
the server applies the caller's scope.

### Change Creation Campus Validation

`POST /api/v1/changes` retains the frontend-provided `clientCampusId`: it
identifies the client/requesting campus and is not derived from the ChangeLead's
JWT. The owner campus is derived from the authenticated ChangeLead's JWT.
Before persistence, Change Service calls Org Service with `HEAD
/campus/{clientCampusId}`. A `404` rejects the request, while authorization or
availability failures fail closed with `503`; no Change key is allocated and no
Change is persisted.

### Service-to-Service Contracts

Change Service uses OAuth2 client credentials for outbound User Service and Org
Service calls. It forwards the caller's bearer token only where the receiving
service must evaluate the caller's authorization; the confidential client does
not replace that user-context token. The externally observable contracts are
kept minimal:

- User Service: `GET /api/v1/users/{userId}/access-context` returns identity
  access facts required to validate a TeamLead assignment, not profile data.
- Org Service: `HEAD /campus/{campusId}` verifies that a requested client campus
  exists before a Change is created.
- Change Service: `HEAD /api/v1/changes/{changeId}` is restricted to callers
  with `CHANGE_SERVICE_INTERNAL_CALLER` and is intended for existence checks by
  another service. It returns no response body.

Calls fail closed when a required dependency is unavailable. Each remote service
owns its own authorization decision and must validate the propagated access
token according to its own resource-server rules.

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
