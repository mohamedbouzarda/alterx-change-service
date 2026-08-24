# AlterX — Change Service

[![Java 21](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot 3.4.5](https://img.shields.io/badge/Spring_Boot-3.4.5-brightgreen?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Hexagonal Architecture](https://img.shields.io/badge/Architecture-Hexagonal_DDD-blue?logo=diagram-next&logoColor=white)](https://alistair.cockburn.us/hexagonal-architecture/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17.10-blue?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Apache Kafka](https://img.shields.io/badge/Apache_Kafka-3.x-red?logo=apachekafka&logoColor=white)](https://kafka.apache.org/)
[![Keycloak](https://img.shields.io/badge/Keycloak-JWT_OIDC-red?logo=keycloak&logoColor=white)](https://www.keycloak.org/)
[![Coverage 92%](https://img.shields.io/badge/Coverage-92.2%25-green?logo=jacoco&logoColor=white)](target/site/jacoco/index.html)
[![Tests 496 Passing](https://img.shields.io/badge/Tests-496_Passed-brightgreen?logo=junit5&logoColor=white)](src/test/java)

`change-service` is the core Change Management microservice of the **AlterX** enterprise platform. It serves as the authoritative aggregate orchestrator for IT and infrastructure change requests, governing change lifecycles from draft creation through team reviews, outsourcing approvals, scheduling handoffs, multi-team execution, and audit trail completion.

Built strictly upon **Domain-Driven Design (DDD)** and **Hexagonal Architecture (Ports and Adapters)**, the domain and application layers remain 100% pure Java and framework-free, isolating business invariants from infrastructure concerns such as Spring, Hibernate/JPA, Kafka messaging, and S3-compatible storage.

---

## Table of Contents

- [Business Mission & 5 Business Phases](#business-mission--5-business-phases)
- [UML 2 Use Case Diagram](#uml-2-use-case-diagram)
- [UML 2 State Machine Diagram](#uml-2-state-machine-diagram)
- [Domain Model & UML 2 Class Diagram](#domain-model--uml-2-class-diagram)
- [Hexagonal Architecture & Layer Boundaries](#hexagonal-architecture--layer-boundaries)
- [Database Schema & Physical ERD](#database-schema--physical-erd)
- [Technology Stack](#technology-stack)
- [Project Directory Structure](#project-directory-structure)
- [Prerequisites & Local Environment Setup](#prerequisites--local-environment-setup)
- [Configuration Reference](#configuration-reference)
- [REST API Reference & Role Matrix](#rest-api-reference--role-matrix)
- [Event-Driven Architecture (EDA) & Outbox Pattern](#event-driven-architecture-eda--outbox-pattern)
- [Resilience, Idempotency & Distributed Jobs](#resilience-idempotency--distributed-jobs)
- [Testing & Quality Assurance](#testing--quality-assurance)
- [Observability, Health & Security Hardening](#observability-health--security-hardening)
- [Maintainer](#maintainer)

---

## Business Mission & 5 Business Phases

The AlterX Change Management platform orchestrates enterprise infrastructure modifications across 5 strict business phases:

```text
  Phase 1: Draft & Team Review  ──►  Phase 2: Outsourcing Approval  ──►  Phase 3: Scheduling
          (change-service)                    (review-service)                (scheduler-service)
                                                                                       │
                                                                                       ▼
  Phase 5: Post-Implementation  ◄──  Phase 4: Multi-Team Execution  ◄──────────────────┘
        (incident-service)                    (change-service)
```

1. **Phase 1 — Draft & Team Review (`change-service`)**:
   - **ChangeLead** creates the `Change` (the Aggregate Root) and decomposes it into granular `Action` part entities.
   - Actions are assigned to **TeamLeads** via `ReviewAssignment` association entities.
   - Team Leads have **48 hours** to `ACCEPT`, `REJECT`, or `REQUEST_REWORK`. An automated background cron job triggers auto-rejection upon inactivity.
   - **Phase Gate**: The Change cannot leave this phase until **ALL Actions** reach the `READY_FOR_EXECUTION` status.
2. **Phase 2 — Outsourcing Manager Approval (`review-service`)**:
   - **OutSourcingManager** reviews the aggregated Change proposal.
   - `APPROVED` $\rightarrow$ Transitions Change to `APPROVED_FOR_SCHEDULING`.
   - `REJECTED` $\rightarrow$ Change is permanently `CANCELLED`.
   - `REQUEST_REWORK` $\rightarrow$ Returns Change directly to `TEAM_REVIEW`. Unchanged approved actions remain ready; only modified actions reopen for review.
3. **Phase 3 — Scheduling (`scheduler-service`)**:
   - **ChangeManager** sets Start Date and Due Date.
   - Confirmation event received $\rightarrow$ Change becomes `READY_FOR_IMPLEMENTATION`.
4. **Phase 4 — Execution (`change-service`)**:
   - When the scheduled Start Date arrives $\rightarrow$ Change becomes `IN_PROGRESS`.
   - Team Leads execute and mark their assigned Actions as `DONE`.
   - **Phase Gate**: When **ALL Actions** are `DONE`, the ChangeLead marks the Change as `COMPLETED`.
5. **Phase 5 — Post-Implementation (`incident-service`)**:
   - **IncidentManager** logs post-implementation incidents against the Change if operational anomalies occur.

---

## UML 2 Use Case Diagram

The Use Case model defines the functional interactions between human actors, external microservices, and the autonomous background **System Scheduler**:

```mermaid
flowchart LR
    %% Actors
    actorCL(["fa:fa-user ChangeLead"])
    actorTL(["fa:fa-user TeamLead"])
    actorOSM(["fa:fa-user-tie OutSourcingManager"])
    actorCM(["fa:fa-user-clock ChangeManager"])
    actorSYS(["fa:fa-cogs System (Cron Jobs)"])

    %% Subsystem Boundary
    subgraph CS["Change Service Subsystem"]
        %% Change Management Use Cases
        UC_Create(["Create Change Draft"])
        UC_Update(["Update Change & Risk Assessment"])
        UC_StartReview(["Start Team Review"])
        UC_SubmitOSM(["Submit to Outsourcing Review"])
        UC_Complete(["Complete Change"])
        UC_Cancel(["Cancel Change"])
        UC_SoftDelete(["Soft Delete & Restore Change"])

        %% Action & Review Use Cases
        UC_ManageActions(["Manage Actions (Add, Update, Remove)"])
        UC_AssignTL(["Assign Action to TeamLead(s)"])
        UC_ReviewAction(["Review Action (Accept / Reject / Rework)"])
        UC_RemindTL(["Remind Pending TeamLeads"])
        UC_MarkDone(["Mark Assigned Action as Done"])

        %% Attachment Use Cases
        UC_Attachments(["Upload & Delete Attachments (Max 20)"])

        %% External Service Handoffs
        UC_RecordOSM(["Record Outsourcing Decision"])
        UC_Schedule(["Mark Change as Scheduled"])
        UC_StartExec(["Start Change Execution"])

        %% System Cron Use Cases
        UC_AutoReject(["Auto-Reject 48h Expired Assignments"])
        UC_OutboxRelay(["Relay Outbox Events to Kafka"])
        UC_PurgeOutbox(["Purge Published Outbox Events (>14d)"])
        UC_PurgeIdempotency(["Purge Processed Message Records (>30d)"])
        UC_HardDelete(["Hard Delete Soft-Deleted Changes (>30d)"])
    end

    %% ChangeLead Relations
    actorCL --> UC_Create
    actorCL --> UC_Update
    actorCL --> UC_StartReview
    actorCL --> UC_ManageActions
    actorCL --> UC_AssignTL
    actorCL --> UC_RemindTL
    actorCL --> UC_SubmitOSM
    actorCL --> UC_Complete
    actorCL --> UC_Cancel
    actorCL --> UC_SoftDelete
    actorCL --> UC_Attachments

    %% TeamLead Relations
    actorTL --> UC_ReviewAction
    actorTL --> UC_MarkDone

    %% External Actors
    actorOSM --> UC_RecordOSM
    actorCM --> UC_Schedule
    actorCM --> UC_StartExec

    %% System Scheduler Relations
    actorSYS --> UC_AutoReject
    actorSYS --> UC_OutboxRelay
    actorSYS --> UC_PurgeOutbox
    actorSYS --> UC_PurgeIdempotency
    actorSYS --> UC_HardDelete
```

---

## UML 2 State Machine Diagram

The state machine enforces enterprise compliance gates across the `Change` Aggregate Root and its `Action` / `ReviewAssignment` part entities:

```mermaid
stateDiagram-v2
    [*] --> DRAFT : createChange()
    
    DRAFT --> TEAM_REVIEW : startTeamReview() [hasAtLeastOneAction]
    DRAFT --> CANCELLED : cancel()
    DRAFT --> DELETED : delete()
    
    state TEAM_REVIEW {
        [*] --> ActionReviewInProgress
        ActionReviewInProgress --> AllActionsReady : all Actions READY_FOR_EXECUTION
        ActionReviewInProgress --> ActionReviewInProgress : assignTeamLead() / recordReviewDecision()
        ActionReviewInProgress --> ActionReviewInProgress : timeout48h / autoRejectAssignment()
    }

    TEAM_REVIEW --> PENDING_OUTSOURCING_REVIEW : submitToOutsourcingReview() [allActionsReady]
    TEAM_REVIEW --> CANCELLED : cancel()
    TEAM_REVIEW --> DELETED : delete()

    state PENDING_OUTSOURCING_REVIEW {
        [*] --> AwaitingOutsourcingDecision
        AwaitingOutsourcingDecision --> DecisionApproved : decision == APPROVED
        AwaitingOutsourcingDecision --> DecisionRework : decision == REQUEST_REWORK
        AwaitingOutsourcingDecision --> DecisionRejected : decision == REJECTED
    }

    PENDING_OUTSOURCING_REVIEW --> APPROVED_FOR_SCHEDULING : recordOutsourcingDecision(APPROVED)
    PENDING_OUTSOURCING_REVIEW --> TEAM_REVIEW : recordOutsourcingDecision(REQUEST_REWORK)\n[reopens only edited actions]
    PENDING_OUTSOURCING_REVIEW --> CANCELLED : recordOutsourcingDecision(REJECTED)

    APPROVED_FOR_SCHEDULING --> READY_FOR_IMPLEMENTATION : markAsScheduled(startDate, dueDate)
    APPROVED_FOR_SCHEDULING --> CANCELLED : cancel()

    READY_FOR_IMPLEMENTATION --> IN_PROGRESS : startExecution() [now >= startDate]
    READY_FOR_IMPLEMENTATION --> CANCELLED : cancel()

    state IN_PROGRESS {
        [*] --> ActionExecution
        ActionExecution --> ActionExecution : markActionAsDone() [caller has APPROVED assignment]
        ActionExecution --> AllActionsCompleted : all Actions DONE
    }

    IN_PROGRESS --> COMPLETED : completeChange() [allActionsDone]
    IN_PROGRESS --> CANCELLED : cancel()

    DELETED --> DRAFT : restore() [was DRAFT]
    DELETED --> TEAM_REVIEW : restore() [was TEAM_REVIEW]
    DELETED --> HARD_DELETED : hardDeleteExpired() [deleted > 30 days]

    COMPLETED --> [*]
    CANCELLED --> [*]
    HARD_DELETED --> [*]
```

---

## Domain Model & UML 2 Class Diagram

In Domain-Driven Design, **an aggregate has exactly one Aggregate Root**. In this bounded context:
- `Change` is the **Aggregate Root** (inherits from `AbstractAggregateRoot<UUID>`).
- `Action`, `Attachment`, and `ReviewAssignment` are **part entities** contained within the aggregate boundary.
- Outer layers manipulate part entities strictly through delegation methods on the `Change` Aggregate Root.

```mermaid
classDiagram
    direction TB

    %% Seedwork Base Classes
    class AbstractAggregateRoot~ID~ {
        <<abstract>>
        #ID id
        -Map~UUID, IDomainEvent~ domainEvents
        +getId() ID
        +raiseDomainEvents(IDomainEvent... events) void
        +pullDomainEvents() List~IDomainEvent~
        +clearDomainEvents() void
    }

    %% Aggregate Root
    class Change {
        -ChangeKey key
        -Title title
        -Description description
        -CampusId clientCampusId
        -CampusId ownerCampusId
        -ChangeStatus status
        -Probability probability
        -ImpactLevel impactLevel
        -RiskAssessment riskAssessment
        -ChangeLeadId changeLeadId
        -Instant createdAt
        -boolean deleted
        -ActionCollection actions
        -AttachmentCollection attachments
        +create(ChangeLeadId, Title, Description, CampusId, CampusId, Probability, ImpactLevel) Change$
        +startTeamReview() void
        +addAction(Title, Description, RollbackPlan) UUID
        +updateAction(UUID, Title, Description, RollbackPlan) void
        +removeAction(UUID) void
        +assignTeamLeadToAction(UUID, TeamLeadId) UUID
        +recordTeamLeadDecision(UUID, UUID, TeamLeadId, ReviewDecision, String) void
        +autoRejectExpiredAssignments(Instant) int
        +submitToOutsourcingReview() void
        +recordOutsourcingDecision(ReviewDecision, String) void
        +markAsScheduled() void
        +startExecution() void
        +markActionAsDone(UUID, TeamLeadId) void
        +complete() void
        +cancel() void
        +addAttachment(AttachmentName, AttachmentExtension, String) UUID
        +removeAttachment(UUID) void
        +delete() void
        +restore() void
    }

    %% Part Entities
    class Action {
        -UUID id
        -Title title
        -Description description
        -RollbackPlan rollbackPlan
        -ActionStatus status
        -Instant createdAt
        -ReviewAssignmentCollection teamLeadAssignments
        ~assignTeamLead(TeamLeadId) UUID
        ~recordDecision(UUID, TeamLeadId, ReviewDecision, String) void
        ~autoRejectExpired(Instant) boolean
        ~markAsDone(TeamLeadId) void
        ~reopenReview() void
        +getId() UUID
        +getStatus() ActionStatus
    }

    class Attachment {
        -UUID id
        -AttachmentName name
        -AttachmentExtension extension
        -String storagePath
        +getId() UUID
        +getName() AttachmentName
        +getExtension() AttachmentExtension
        +getStoragePath() String
    }

    class ReviewAssignment {
        -UUID id
        -TeamLeadId teamLeadId
        -Instant assignedAt
        -PreviousAssignmentId previousAssignmentId
        -ReviewDecision reviewDecision
        -Instant reviewedAt
        -String justification
        ~recordDecision(ReviewDecision, String) void
        ~autoReject() void
        +getId() UUID
        +getTeamLeadId() TeamLeadId
        +getReviewDecision() ReviewDecision
        +isPending() boolean
    }

    %% Value Objects
    class ChangeKey {
        <<Value Object>>
        -String value
        +of(String)$ ChangeKey
    }
    class Title {
        <<Value Object>>
        -String value
        +of(String)$ Title
    }
    class Description {
        <<Value Object>>
        -String value
        +required(String)$ Description
        +empty()$ Description
    }
    class RiskAssessment {
        <<Value Object>>
        -int score
        -RiskLevel level
        +calculate(Probability, ImpactLevel)$ RiskAssessment
    }
    class RollbackPlan {
        <<Value Object>>
        -String value
        +of(String)$ RollbackPlan
    }
    class ChangeLeadId {
        <<Value Object>>
        -UUID value
        +of(UUID)$ ChangeLeadId
    }
    class TeamLeadId {
        <<Value Object>>
        -UUID value
        +of(UUID)$ TeamLeadId
    }
    class CampusId {
        <<Value Object>>
        -UUID value
        +of(UUID)$ CampusId
    }

    %% Enumerations
    class ChangeStatus {
        <<enumeration>>
        DRAFT
        TEAM_REVIEW
        PENDING_OUTSOURCING_REVIEW
        APPROVED_FOR_SCHEDULING
        READY_FOR_IMPLEMENTATION
        IN_PROGRESS
        COMPLETED
        CANCELLED
    }

    class ActionStatus {
        <<enumeration>>
        DRAFT
        IN_REVIEW
        READY_FOR_EXECUTION
        REWORK_REQUESTED
        IN_PROGRESS
        DONE
    }

    class ReviewDecision {
        <<enumeration>>
        APPROVED
        REJECTED
        REQUEST_REWORK
    }

    class RiskLevel {
        <<enumeration>>
        LOW
        MEDIUM
        HIGH
        CRITICAL
    }

    class Probability {
        <<enumeration>>
        LOW
        MEDIUM
        HIGH
    }

    class ImpactLevel {
        <<enumeration>>
        LOW
        MEDIUM
        HIGH
    }

    %% Inheritance & Compositions
    AbstractAggregateRoot <|-- Change : extends
    Change "1" *-- "0..*" Action : aggregate contains (part entity)
    Change "1" *-- "0..20" Attachment : aggregate contains (part entity)
    Action "1" *-- "0..*" ReviewAssignment : manages (association entity)

    %% Value Object Associations
    Change --> ChangeKey : identified by
    Change --> Title
    Change --> Description
    Change --> RiskAssessment
    Change --> ChangeLeadId : created by
    Change --> CampusId : client & owner
    Change --> ChangeStatus : lifecycle

    Action --> Title
    Action --> Description
    Action --> RollbackPlan
    Action --> ActionStatus : state

    ReviewAssignment --> TeamLeadId : assigned to
    ReviewAssignment --> ReviewDecision : decision

    RiskAssessment --> RiskLevel
    RiskAssessment --> Probability
    RiskAssessment --> ImpactLevel
```

---

## Hexagonal Architecture & Layer Boundaries

The service is engineered with strict inward dependencies. Domain and Application layers are 100% framework-free (no Spring, Hibernate, or Jackson imports):

```mermaid
flowchart TB
    subgraph DrivingAdapters ["Driving / Inbound Adapters (Primary)"]
        REST["REST API Controllers\n(Spring MVC / SpringDoc)"]
        KafkaIn["Kafka Message Listeners\n(Outsourcing Decision, Schedule Confirmed...)"]
        Schedulers["ShedLock Distributed Schedulers\n(Auto-Reject, Outbox Relay, Retention)"]
    end

    subgraph ApplicationLayer ["Application Layer (Use Cases & Ports)"]
        subgraph InboundPorts ["Inbound Ports (Use Cases)"]
            CmdHandlers["24 Command Handlers\n(CreateChangeHandler, AssignTeamLeadHandler...)"]
            QueryHandlers["10 Query Handlers\n(FilterChangesHandler, GetChangeByIdHandler...)"]
        end
        subgraph OutboundPorts ["Outbound Ports (SPIs)"]
            RepoPort["IChangeRepository"]
            PubPort["IEventPublisher"]
            StoragePort["IFileStoragePort"]
            UserPort["IUserServiceClient"]
            OrgPort["IOrgServiceClient"]
        end
    end

    subgraph DomainCore ["Domain Core (Pure Java)"]
        AggRoot["Change (Aggregate Root)"]
        PartEnt["Action, Attachment, ReviewAssignment\n(Part Entities)"]
        VOs["Value Objects & Policies\n(ChangeKey, RiskAssessment, Title...)"]
        DomainEvts["Domain Events\n(ChangeCreatedEvent, ActionCompletedEvent...)"]
    end

    subgraph DrivenAdapters ["Driven / Outbound Adapters (Secondary)"]
        JPA["PostgreSQL Persistence\n(Spring Data JPA / QueryDSL / HikariCP)"]
        KafkaOut["Transactional Outbox Relay\n(Apache Kafka Producer)"]
        S3Storage["MinIO / S3 Storage Adapter\n(File Blobs & Virus Checks)"]
        Feign["OpenFeign Remote Clients\n(User Service & Org Service)"]
    end

    %% Inbound Invocations
    REST --> InboundPorts
    KafkaIn --> InboundPorts
    Schedulers --> InboundPorts

    %% Application to Domain
    InboundPorts --> DomainCore

    %% Application to Outbound SPIs
    InboundPorts --> OutboundPorts

    %% SPI Implementations
    RepoPort <|.. JPA
    PubPort <|.. KafkaOut
    StoragePort <|.. S3Storage
    UserPort <|.. Feign
    OrgPort <|.. Feign
```

---

## Database Schema & Physical ERD

The persistence schema is completely managed through Flyway migrations (`V1__core_domain_schema.sql`, `V2__infrastructure_schema.sql`, `V3__performance_indexes.sql`):

![Change Service Database Schema](./docs/images/change_db_diagram_dark.png)
---

## Technology Stack

| Layer / Concern | Technology | Description |
| :--- | :--- | :--- |
| **Runtime & Language** | **Java 21 (LTS)** | Leveraging Records, Pattern Matching, Sealed Classes, and Virtual Threads |
| **Framework** | **Spring Boot 3.4.5** | Core runtime container, Dependency Injection, Auto-configuration |
| **Persistence & ORM** | **PostgreSQL 16**, **Hibernate 6**, **Spring Data JPA** | Relational storage with HikariCP, batch inserts, and optimistic locking |
| **Query Engine** | **QueryDSL 5.1** | Typesafe, dynamic query composition for filtered pagination |
| **Database Migrations** | **Flyway 10** | Schema evolution with tracked, idempotent migration scripts |
| **Messaging & Broker** | **Apache Kafka 3.x**, **Spring Kafka** | Event-driven integration with idempotent publishing & manual ack |
| **Security & IAM** | **Keycloak (OAuth2 / OIDC)** | Stateless JWT validation, role-based method security (`@RolesAllowed`) |
| **Resilience & Fault Tolerance** | **Resilience4j**, **Spring Cloud OpenFeign** | Circuit breakers, retries, and rate limiters on outbound service calls |
| **Distributed Scheduling** | **ShedLock 6** | Distributed lock coordination across multiple service replicas |
| **Object Storage** | **MinIO SDK (S3-Compatible)** | Scalable document and attachment file storage |
| **Testing** | **JUnit 5**, **Mockito**, **AssertJ**, **Testcontainers** | Comprehensive unit, slice, and containerized PostgreSQL integration tests |
| **API Documentation** | **SpringDoc OpenAPI 2.8** | Automated OpenAPI 3.0 specification and Swagger UI |

---

## Project Directory Structure

```text
src/main/java/org/dxc/changeservice/
├── change/                                     # Core Change Management Bounded Context
│   ├── domain/                                 # Pure Java Domain Model
│   │   ├── entities/                           # Change (Aggregate Root), Action, Attachment, ReviewAssignment
│   │   ├── valueobjects/                       # ChangeKey, Title, RiskAssessment, CampusId...
│   │   ├── events/                             # ChangeCreatedEvent, ActionCompletedEvent...
│   │   ├── exceptions/                         # Domain Invariant Exceptions
│   │   └── policy/                             # Domain Constraints & Business Thresholds
│   ├── application/                            # Shared Application Contracts & Repository Interfaces
│   ├── features/                               # Vertical Slice Feature Modules
│   │   ├── commands/                           # 24 Write Features (create_change, assign_team_lead...)
│   │   │   └── <feature_name>/
│   │   │       ├── application/                # Command Handler, Port Interfaces, Command Record
│   │   │       └── adapter/                    # In/Out Adapters (Web Controller, Kafka Producer...)
│   │   └── queries/                            # 10 Read Features (filter_changes, get_change_by_id...)
│   │       └── <feature_name>/
│   │           ├── application/                # Query Handler, Query DTOs, Projections
│   │           └── adapter/                    # In/Out Adapters (Web Controller, JPA Queries...)
│   └── adapter/                                # Context-wide Infrastructure Adapters
│       ├── in/web/security/                    # ChangeReadAccessAuthorizer & Security Helpers
│       └── out/persistence/jpa/                # ChangeJpaEntity, Repositories, Mappers, Predicates
├── outbox/                                     # Transactional Outbox Bounded Context
│   ├── domain/                                 # Outbox Event Aggregate & Value Objects
│   ├── application/                            # Outbox Command/Query Handlers
│   └── adapter/                                # Outbox JPA/JDBC Adapters, Scheduler Job & Kafka Relay
├── idempotency/                                # Idempotent Consumer Bounded Context
│   └── features/commands/                      # Aspect & Database Deduplication Store
├── seedwork/                                   # Shared Kernel / Reusable Seedwork Building Blocks
│   ├── domain/                                 # Base AggregateRoot, Entity, DomainEvent abstractions
│   ├── application/                            # Standard Port Interfaces (ICommandHandler, IQueryHandler)
│   ├── adapter/                                # S3 Storage, Global Exception Handlers, MDC Filters
│   └── pagination/                             # Pagination & Sorting Value Objects (PageQuery, PageResult...)
└── config/                                     # Infrastructure & Spring Configuration Wiring
```

---

## Prerequisites & Local Environment Setup

### Prerequisites
- **JDK 21** installed and configured in `JAVA_HOME`.
- **Docker** & **Docker Compose** (for PostgreSQL, Kafka, Keycloak, and MinIO).
- Standalone Maven is optional; the project includes the **Maven Wrapper** (`./mvnw`).

### Step 1: Configure Environment

```bash
# Clone the repository
git clone https://github.com/pfe-2026-org/change-service.git
cd change-service

# Create local environment configuration from template
cp .env.example .env
```

Review `.env` and verify local connection settings:
```properties
SERVER_PORT=8080
DB_HOST=localhost
DB_PORT=5432
DB_NAME=change_service_db
DB_USER=postgres
DB_PASSWORD=postgres
KC_ISSUER_URI=http://localhost:8081/realms/alterx
KEYCLOAK_ISSUER_URI=http://localhost:8081/realms/alterx
KC_CHANGE_SERVCIE_ID=change-service
KC_CHANGE_SERVICE_SECRET=change-service-secret
KAFKA_BOOTSTRAP_SERVERS=localhost:9092
OBJECT_STORAGE_ENDPOINT=http://localhost:9000
OBJECT_STORAGE_ACCESS_KEY=minioadmin
OBJECT_STORAGE_SECRET_KEY=minioadmin
OBJECT_STORAGE_BUCKET_NAME=change-attachments
USER_SERVICE_URL=http://localhost:8082
ORG_SERVICE_URL=http://localhost:8083
PUBLIC_API_DOCS=true
PUBLIC_METRICS=true
```

### Step 2: Start Platform Infrastructure

Start the shared platform stack (PostgreSQL, Kafka, Keycloak, MinIO) from the platform orchestration directory:

```bash
cd ../alterx-platform/local
docker compose up -d
```

### Step 3: Run the Microservice

Load `.env` into your shell and start `change-service` with the `local` profile:

```bash
cd /path/to/change-service

# Export environment variables
set -a
source .env
set +a

# Run using Maven wrapper
SPRING_PROFILES_ACTIVE=local ./mvnw spring-boot:run
```

The service starts on port `8080`.

---

## Configuration Reference

| Environment Variable | Required | Default / Example | Purpose |
| :--- | :---: | :--- | :--- |
| `SERVER_PORT` | Yes | `8080` | HTTP port the microservice listens on |
| `DB_HOST` | Yes | `localhost` | PostgreSQL hostname |
| `DB_PORT` | Yes | `5432` | PostgreSQL port |
| `DB_NAME` | Yes | `change_service_db` | Database name |
| `DB_USER` | Yes | `postgres` | Database username |
| `DB_PASSWORD` | Yes | `postgres` | Database password |
| `KC_ISSUER_URI` | Yes | `http://localhost:8081/realms/alterx` | Keycloak realm OIDC issuer URI for JWT validation |
| `KEYCLOAK_ISSUER_URI` | Yes | `http://localhost:8081/realms/alterx` | Keycloak token endpoint base URI for OAuth2 client credentials |
| `KC_CHANGE_SERVCIE_ID` | Yes | `change-service` | OAuth2 Client ID for service-to-service calls |
| `KC_CHANGE_SERVICE_SECRET`| Yes | `********` | OAuth2 Client Secret for service-to-service calls |
| `KAFKA_BOOTSTRAP_SERVERS` | Yes | `localhost:9092` | Kafka broker bootstrap list |
| `OBJECT_STORAGE_ENDPOINT` | Yes | `http://localhost:9000` | S3 / MinIO object storage endpoint |
| `OBJECT_STORAGE_ACCESS_KEY`| Yes | `minioadmin` | S3 access key ID |
| `OBJECT_STORAGE_SECRET_KEY`| Yes | `minioadmin` | S3 secret access key |
| `OBJECT_STORAGE_BUCKET_NAME`| Yes| `change-attachments`| Target bucket name for Change attachments |
| `USER_SERVICE_URL` | Yes | `http://localhost:8082` | Outbound User Service base URL |
| `ORG_SERVICE_URL` | Yes | `http://localhost:8083` | Outbound Org Service base URL (Campus validation) |
| `PUBLIC_API_DOCS` | No | `false` (prod) / `true` (dev) | Enable public Swagger UI without JWT authentication |
| `PUBLIC_METRICS` | No | `false` (prod) / `true` (dev) | Enable public Actuator Prometheus metrics endpoint |

---

## REST API Reference & Role Matrix

All endpoints require a valid Keycloak Bearer JWT unless public docs are explicitly enabled. Roles are mapped to `ROLE_<ROLE_NAME>` authorities.

### Change Aggregate Endpoints

| Method | Path | Description | Required Role |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/changes` | Create a new Change draft | `ChangeLead` |
| `GET` | `/api/v1/changes` | Paginated search & filter for Changes (server-scoped) | `Authenticated` |
| `GET` | `/api/v1/changes/{changeId}` | Get Change details by UUID | `Authenticated` |
| `GET` | `/api/v1/changes/by-key/{key}`| Get Change details by business key (`CHG-YYYYMM-NNNN`) | `Authenticated` |
| `PUT` | `/api/v1/changes/{changeId}` | Update Change title, description, or risk assessment | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/team-review` | Start Team Review phase | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/submit-to-review` | Submit Change to Outsourcing Manager | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/complete` | Complete Change after all actions are done | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/cancel` | Cancel Change | `ChangeLead`, `SupplierManager` |
| `DELETE`| `/api/v1/changes/{changeId}` | Soft delete Change | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/restore` | Restore soft-deleted Change | `ChangeLead` |
| `HEAD` | `/api/v1/changes/{changeId}` | Verify Change existence (service-to-service) | `CHANGE_SERVICE_INTERNAL_CALLER` |

### Action Part Entity Endpoints

| Method | Path | Description | Required Role |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/changes/{changeId}/actions` | Add a single Action to Change | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/actions/batch` | Add multiple Actions in a single transaction | `ChangeLead` |
| `GET` | `/api/v1/changes/{changeId}/actions` | Paginated list of Actions within Change | `Authenticated` |
| `GET` | `/api/v1/changes/{changeId}/actions/{actionId}` | Get single Action details | `Authenticated` |
| `PUT` | `/api/v1/changes/{changeId}/actions/{actionId}` | Update Action title, description, rollback plan | `ChangeLead` |
| `DELETE`| `/api/v1/changes/{changeId}/actions/{actionId}` | Remove Action from Change | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/actions/{actionId}/done` | Mark Action as DONE | `TeamLead` |

### Review Assignment Endpoints

| Method | Path | Description | Required Role |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/changes/{changeId}/actions/{actionId}/review-assignments` | Assign Action to a Team Lead | `ChangeLead` |
| `GET` | `/api/v1/changes/{changeId}/actions/{actionId}/review-assignments` | Filter assignments for Action | `Authenticated` |
| `POST` | `/api/v1/changes/{changeId}/actions/{actionId}/review-assignments/{assignmentId}/decisions` | Record Team Lead review decision | `TeamLead` |
| `POST` | `/api/v1/changes/{changeId}/remind-pending-team-leads` | Trigger review reminder notifications | `ChangeLead` |

### Attachment Endpoints

| Method | Path | Description | Required Role |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/changes/{changeId}/attachments` (Multipart) | Upload single attachment file | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/attachments/batch` (Multipart) | Upload multiple attachment files | `ChangeLead` |
| `GET` | `/api/v1/changes/{changeId}/attachments` | List attachment metadata for Change | `Authenticated` |
| `DELETE`| `/api/v1/changes/{changeId}/attachments/{attachmentId}` | Delete attachment from Change and S3 | `ChangeLead` |

---

## Event-Driven Architecture (EDA) & Outbox Pattern

The service uses a **Transactional Outbox Pattern** to ensure zero message loss without distributed two-phase commit transactions:

```text
HTTP Request ──► [ Command Handler ] ──► [ Write Aggregate & Outbox Table ] (Atomic DB Commit)
                                                              │
   ┌──────────────────────────────────────────────────────────┘
   ▼
[ Outbox Relay Job (ShedLock) ] ──► Read Unpublished Events ──► Kafka Producer ──► [ Apache Kafka ]
   │
   └─► Mark Event as Published
```

### Produced Kafka Topics

| Logical Category | Kafka Topic Name | Outbox Domain Event Type |
| :--- | :--- | :--- |
| **Review Requests** | `change.review-requests.v1` | `CHANGE_SUBMITTED_FOR_OUTSOURCING_REVIEW` |
| **Scheduling Requests** | `change.scheduling-requests.v1` | `CHANGE_APPROVED_FOR_SCHEDULING` |
| **Notification Events** | `change.notification-events.v1` | `TEAM_LEAD_DECISION_RECORDED`<br>`TEAM_LEAD_ASSIGNMENT_AUTO_REJECTED`<br>`PENDING_TEAM_LEADS_REMINDER_REQUESTED`<br>`OUTSOURCING_MANAGER_DECISION_RECORDED`<br>`CHANGE_SCHEDULED`<br>`CHANGE_EXECUTION_STARTED`<br>`ACTION_COMPLETED`<br>`CHANGE_COMPLETED`<br>`CHANGE_CANCELLED` |

### Consumed Kafka Topics

| Kafka Topic Name | Consumer Component | Event Description | Handled Action |
| :--- | :--- | :--- | :--- |
| `review.outsourcing-decision-recorded.v1` | `OutsourcingDecisionEventConsumer` | Outsourcing Manager approves/rejects/requests rework | Updates Change status & reopens actions if rework requested |
| `scheduler.schedule-confirmed.v1` | `ScheduleConfirmedEventConsumer` | Scheduler confirms implementation dates | Transitions Change to `READY_FOR_IMPLEMENTATION` |
| `scheduler.execution-started.v1` | `ChangeExecutionStartedEventConsumer` | Start date window arrives | Transitions Change to `IN_PROGRESS` |

---

## Resilience, Idempotency & Distributed Jobs

### Idempotent Consumer Aspect
All incoming Kafka listeners are guarded by the `@IdempotentConsumer` aspect. When an event arrives:
1. The consumer checks the `idempotent_consumers` table with the event's unique `eventId` and `consumerGroup`.
2. If already present, the event is immediately acknowledged and discarded without duplicate execution.
3. If new, it is atomically inserted during the consumer transaction.

### Resilience4j Circuit Breakers
Outbound calls via OpenFeign to `user-service` and `org-service` are wrapped with:
- **Count-based Circuit Breakers** (50% failure rate threshold, 15s open state wait duration).
- **Automatic Retries** (2 attempts for transient I/O exceptions, ignoring 404 Not Found).
- **Rate Limiters** (50 requests/sec limit).

### ShedLock Scheduled Background Jobs
- **Auto-Reject Inactive Assignments Job**: Runs every 100 seconds to auto-reject review assignments older than 48 hours.
- **Outbox Publisher Job**: Polls unpublished outbox records every 5 seconds and publishes them to Kafka.
- **Outbox Retention Cleanup Job**: Purges published outbox events older than 14 days daily at 02:30 UTC.
- **Processed Messages Retention Job**: Purges idempotency records older than 30 days daily at 03:00 UTC.
- **Hard Delete Expired Changes Job**: Permanently purges soft-deleted Changes older than 30 days daily at 02:00 UTC.

---

## Testing & Quality Assurance

The project enforces strict unit and integration testing standards with high coverage:

### Running Test Suites

```bash
# Run all unit and slice tests
./mvnw test

# Run full verification lifecycle (including Testcontainers integration tests)
./mvnw verify

# Run JaCoCo code coverage report and enforce build quality gates
./mvnw -Pquality verify

# Run fast Semgrep security scan
./scripts/semgrep.sh
```

### Testing Standards Enforced
- **BDD Naming Convention**: `given_[state]_when_[action]_then_[outcome]`.
- **Display Names**: `@DisplayName` present on all test classes.
- **Architectural Rules**: Inner domain/application layers tested without Spring contexts for maximum execution speed.
- **Containerized Integration Tests**: Uses **Testcontainers** to spin up real PostgreSQL instances for JPA repository and transaction testing.

---

## Observability, Health & Security Hardening

- **Health Checks**: `GET /actuator/health` provides aggregated readiness/liveness status including database, Kafka, MinIO, and circuit breaker health indicators.
- **Prometheus Metrics**: `GET /actuator/prometheus` exposes JVM, HikariCP, HTTP latency, and custom domain metrics.
- **MDC Correlation Tracing**: Incoming `X-Correlation-Id` headers are automatically captured by `MdcCorrelationIdFilter` and added to all log statements.
- **Hardened Error Responses**: Prevents stack trace or internal database error leaks in production via structured `ErrorResponse` problem payloads.

---

## Maintainer

**SAADEN Yassin**  
*AlterX Platform Team*
