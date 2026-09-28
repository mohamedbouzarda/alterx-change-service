# AlterX — Change Service

[![Java 21](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot 3.5.16](https://img.shields.io/badge/Spring_Boot-3.5.16-brightgreen?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Hexagonal Architecture](https://img.shields.io/badge/Architecture-Hexagonal_DDD-blue?logo=diagram-next&logoColor=white)](https://alistair.cockburn.us/hexagonal-architecture/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17.10-blue?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Apache Kafka](https://img.shields.io/badge/Apache_Kafka-3.x-red?logo=apachekafka&logoColor=white)](https://kafka.apache.org/)
[![Keycloak](https://img.shields.io/badge/Keycloak-JWT_OIDC-red?logo=keycloak&logoColor=white)](https://www.keycloak.org/)
[![Coverage 94.8%](https://img.shields.io/badge/Line_Coverage-94.8%25-brightgreen?logo=jacoco&logoColor=white)](target/site/jacoco/index.html)
[![Branch Coverage 84.4%](https://img.shields.io/badge/Branch_Coverage-84.4%25-brightgreen?logo=jacoco&logoColor=white)](target/site/jacoco/index.html)
[![Tests 657 Passing](https://img.shields.io/badge/Tests-657_Passed-brightgreen?logo=junit5&logoColor=white)](src/test/java)

`change-service` is the core Change Management microservice of the **AlterX** enterprise platform. It serves as the authoritative aggregate orchestrator for IT and infrastructure change requests, governing change lifecycles from draft creation through team reviews, outsourcing approvals, scheduling handoffs, multi-team execution, and audit trail completion.

Built strictly upon **Domain-Driven Design (DDD)** and **Hexagonal Architecture (Ports and Adapters)**, the domain and application layers remain 100% pure Java and framework-free, isolating business invariants from infrastructure concerns such as Spring, Hibernate/JPA, Kafka messaging, and S3-compatible storage.

---

## Table of Contents

- [UML 2 Activity Diagram](#uml-2-activity-diagram)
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
- [Event-Driven Architecture (EDA) & Outbox Pattern (UML 2 Sequence Diagram)](#event-driven-architecture-eda--outbox-pattern-uml-2-sequence-diagram)
- [Resilience, Idempotency & Distributed Jobs](#resilience-idempotency--distributed-jobs)
- [Testing & Quality Assurance](#testing--quality-assurance)
- [Observability, Health & Security Hardening](#observability-health--security-hardening)
- [Maintainer](#maintainer)

---

## UML 2 Activity Diagram

The AlterX Change Management platform orchestrates enterprise infrastructure modifications across 5 strict business phases. The following **UML 2 Activity Diagram** models both **happy paths** and **unhappy paths** (cancellations, rejections, rework loops, auto-rejection timeouts, and emergency aborts), partitioned into swimlanes representing the responsible actors and microservices:

![UML 2 Activity Diagram](./docs/images/uml_activity_diagram.png)

### The 5 Business Phases Summary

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

The Use Case model defines the functional interactions between **Primary Actors** (initiators on the left), the **Change Service Subsystem**, and **Secondary Actors / External Microservices** (receivers and event providers on the right):

```mermaid
flowchart LR
    %% Primary Actors (Left Side - Initiating Human Roles)
    subgraph PrimaryActors ["Primary Actors (Initiators)"]
        actorCL(["fa:fa-user ChangeLead"])
        actorTL(["fa:fa-user TeamLead"])
    end

    %% Subsystem Boundary
    subgraph CS ["Change Service Subsystem"]
        %% Change Lifecycle Use Cases
        UC_Create(["Create Change Draft"])
        UC_CalcRisk(["Calculate Risk Assessment"])
        UC_ManageChange(["Manage Change Lifecycle"])
        UC_RemindTL(["Remind Pending Reviewers"])
        UC_RestoreChange(["Restore Soft-Deleted Change"])
        UC_SubmitOSM(["Submit to Outsourcing Review"])
        UC_VerifyReady(["Verify All Actions Ready"])
        UC_Complete(["Complete Change"])
        UC_VerifyDone(["Verify All Actions DONE"])
        UC_Cancel(["Cancel Change"])

        %% Action & Review Use Cases
        UC_ManageActions(["Manage Actions (Add/Update/Remove)"])
        UC_AssignTL(["Assign Action to TeamLead(s)"])
        UC_ReviewAction(["Review Assigned Action"])
        UC_ApproveReview(["Approve Action"])
        UC_RejectReview(["Reject Action"])
        UC_ReworkReview(["Request Action Rework"])
        UC_ExecuteAction(["Mark Action as DONE"])

        %% Attachment Use Cases
        UC_Attachments(["Upload & Manage Attachments"])

        %% Integration / Event-Driven Use Cases
        UC_RecordOSM(["Record Outsourcing Decision"])
        UC_ScheduleChange(["Mark Change as Scheduled"])
        UC_StartExec(["Start Change Execution"])
        UC_AutoReject(["Auto-Reject 48h Expired Assignments"])
        UC_OutboxRelay(["Relay Outbox Integration Events"])
        UC_RetentionPurge(["Purge Expired Audit Records (>14d / >30d)"])
    end

    %% Secondary Actors / External Microservices (Right Side - Passive Systems & Event Providers)
    subgraph SecondaryActors ["Secondary Actors (External Microservices & Schedulers)"]
        actorReviewService(["fa:fa-building-shield Review Service\n(review-service)"])
        actorSchedulerService(["fa:fa-calendar-days Scheduler Service\n(scheduler-service)"])
        actorNotificationService(["fa:fa-bell Notification Service\n(notification-service)"])
        actorIncidentService(["fa:fa-triangle-exclamation Incident Service\n(incident-service)"])
        actorSystemScheduler(["fa:fa-clock System Schedulers\n(ShedLock Engine)"])
    end

    %% Primary Actor Direct Associations (Solid Lines / Directed)
    actorCL --> UC_Create
    actorCL --> UC_ManageChange
    actorCL --> UC_ManageActions
    actorCL --> UC_AssignTL
    actorCL --> UC_SubmitOSM
    actorCL --> UC_Complete
    actorCL --> UC_Cancel

    actorTL --> UC_ReviewAction
    actorTL --> UC_ExecuteAction

    %% Mandatory Dependencies (Base -.->|«include»| Included)
    UC_Create -.->|«include»| UC_CalcRisk
    UC_SubmitOSM -.->|«include»| UC_VerifyReady
    UC_Complete -.->|«include»| UC_VerifyDone

    %% Optional Dependencies (Extension -.->|«extend»| Base)
    UC_Attachments -.->|«extend»| UC_Create
    UC_RemindTL -.->|«extend»| UC_ManageChange
    UC_RestoreChange -.->|«extend»| UC_ManageChange

    %% Use Case Generalization / Inheritance (Child -.->|«inherits»| Parent)
    UC_ApproveReview -.->|«inherits»| UC_ReviewAction
    UC_RejectReview -.->|«inherits»| UC_ReviewAction
    UC_ReworkReview -.->|«inherits»| UC_ReviewAction

    %% Secondary Actor Associations & Service Handoffs
    UC_SubmitOSM --> actorReviewService
    actorReviewService --> UC_RecordOSM

    UC_RecordOSM --> actorSchedulerService
    actorSchedulerService --> UC_ScheduleChange
    actorSchedulerService --> UC_StartExec

    actorSystemScheduler --> UC_AutoReject
    actorSystemScheduler --> UC_OutboxRelay
    actorSystemScheduler --> UC_RetentionPurge

    UC_OutboxRelay --> actorNotificationService
    UC_Complete --> actorIncidentService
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

    %% Shared Seedwork Base Class
    class AbstractAggregateRoot~ID~ {
        <<abstract>>
        #ID id
        -Map~UUID, IDomainEvent~ domainEvents
        +getId(): ID
        +raiseDomainEvents(events: IDomainEvent...): void
        +pullDomainEvents(): List~IDomainEvent~
        +clearDomainEvents(): void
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
        +create(leadId: ChangeLeadId, title: Title, desc: Description, client: CampusId, owner: CampusId, prob: Probability, impact: ImpactLevel): Change$
        +startTeamReview(): void
        +addActions(actions: Action...): void
        +removeActions(actionIds: UUID...): void
        +updateAction(actionId: UUID, title: Title, desc: Description, rollback: RollbackPlan): void
        +assignTeamLeadsToAction(actionId: UUID, teamLeadIds: TeamLeadId...): void
        +unassignTeamLeadsFromAction(actionId: UUID, teamLeadIds: TeamLeadId...): void
        +recordTeamLeadDecision(actionId: UUID, assignmentId: UUID, leadId: TeamLeadId, decision: ReviewDecision, justification: String): void
        +autoRejectExpiredAssignments(now: Instant): int
        +submitToOutsourcingReview(): void
        +recordOutsourcingDecision(decision: ReviewDecision, notes: String): void
        +markAsScheduled(): void
        +startExecution(): void
        +markActionAsDone(actionId: UUID, leadId: TeamLeadId): void
        +complete(): void
        +cancel(): void
        +addAttachment(name: AttachmentName, ext: AttachmentExtension, storagePath: String): UUID
        +removeAttachment(attachmentId: UUID): void
        +delete(): void
        +restore(): void
    }

    %% Part Entities
    class Action {
        -UUID id
        -ActionKey key
        -Title title
        -Description description
        -RollbackPlan rollbackPlan
        -ActionStatus status
        -Instant createdAt
        -ReviewAssignmentCollection teamLeadAssignments
        ~assignTeamLead(teamLeadId: TeamLeadId): UUID
        ~recordDecision(assignmentId: UUID, leadId: TeamLeadId, decision: ReviewDecision, justification: String): void
        ~autoRejectExpired(now: Instant): boolean
        ~markAsDone(leadId: TeamLeadId): void
        ~reopenReview(): void
        +getId(): UUID
        +getKey(): ActionKey
        +getStatus(): ActionStatus
    }

    class Attachment {
        -UUID id
        -AttachmentName name
        -AttachmentExtension extension
        -String storagePath
        +getId(): UUID
        +getName(): AttachmentName
        +getExtension(): AttachmentExtension
        +getStoragePath(): String
    }

    class ReviewAssignment {
        -UUID id
        -TeamLeadId teamLeadId
        -Instant assignedAt
        -PreviousAssignmentId previousAssignmentId
        -ReviewDecision reviewDecision
        -Instant reviewedAt
        -String justification
        ~recordDecision(decision: ReviewDecision, justification: String): void
        ~autoReject(): void
        +getId(): UUID
        +getTeamLeadId(): TeamLeadId
        +getReviewDecision(): ReviewDecision
        +isPending(): boolean
    }

    %% Value Objects
    class ChangeKey {
        <<Value Object>>
        -String value
        +of(value: String): ChangeKey$
    }
    class ActionKey {
        <<Value Object>>
        -String value
        +of(value: String): ActionKey$
        +of(changeKey: ChangeKey, sequenceNumber: int): ActionKey$
        +value(): String
    }
    class Title {
        <<Value Object>>
        -String value
        +of(value: String): Title$
    }
    class Description {
        <<Value Object>>
        -String value
        +required(value: String): Description$
        +empty(): Description$
    }
    class RiskAssessment {
        <<Value Object>>
        -int score
        -RiskLevel level
        +calculate(prob: Probability, impact: ImpactLevel): RiskAssessment$
    }
    class RollbackPlan {
        <<Value Object>>
        -String value
        +of(value: String): RollbackPlan$
    }
    class ChangeLeadId {
        <<Value Object>>
        -String value
        +of(value: String): ChangeLeadId$
    }
    class TeamLeadId {
        <<Value Object>>
        -String value
        +of(value: String): TeamLeadId$
    }
    class CampusId {
        <<Value Object>>
        -String value
        +of(value: String): CampusId$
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
        POSSIBLE
        PROBABLE
        HIGHLY_PROBABLE
    }

    class ImpactLevel {
        <<enumeration>>
        MINOR
        MODERATE
        MAJOR
        CRITICAL
    }

    %% Inheritance & Compositions
    AbstractAggregateRoot <|-- Change : extends
    Change "1" *-- "0..*" Action : composition (part entity)
    Change "1" *-- "0..20" Attachment : composition (part entity)
    Action "1" *-- "0..*" ReviewAssignment : composition (association entity)

    %% Value Object Dependencies
    Change ..> ChangeKey
    Change ..> Title
    Change ..> Description
    Change ..> RiskAssessment
    Change ..> ChangeLeadId
    Change ..> CampusId
    Change ..> ChangeStatus

    Action ..> ActionKey
    Action ..> Title
    Action ..> Description
    Action ..> RollbackPlan
    Action ..> ActionStatus

    ReviewAssignment ..> TeamLeadId
    ReviewAssignment ..> ReviewDecision

    RiskAssessment ..> RiskLevel
    RiskAssessment ..> Probability
    RiskAssessment ..> ImpactLevel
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

    %% SPI Realizations (Driven Adapters implement Outbound Ports)
    JPA -.->|implements| RepoPort
    KafkaOut -.->|implements| PubPort
    S3Storage -.->|implements| StoragePort
    Feign -.->|implements| UserPort
    Feign -.->|implements| OrgPort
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
| **Framework** | **Spring Boot 3.5.16** | Core runtime container, Dependency Injection, Auto-configuration |
| **Persistence & ORM** | **PostgreSQL 17.10 / Driver 42.7.12**, **Hibernate 6**, **Spring Data JPA** | Relational storage with HikariCP, batch inserts, and optimistic locking |
| **Query Engine** | **QueryDSL 5.1.0** | Typesafe, dynamic query composition for filtered pagination |
| **Database Migrations** | **Flyway 10** | Schema evolution with tracked, idempotent migration scripts |
| **Messaging & Broker** | **Apache Kafka 3.x**, **Spring Kafka** | Event-driven integration with idempotent publishing & manual ack |
| **Security & IAM** | **Keycloak (OAuth2 / OIDC)** | Stateless JWT validation, role-based method security (`@RolesAllowed`) |
| **Resilience & Fault Tolerance** | **Resilience4j**, **Spring Cloud 2025.0.1 (OpenFeign)** | Circuit breakers, retries, and rate limiters on outbound service calls |
| **Distributed Scheduling** | **ShedLock 5.13.0** | Distributed lock coordination across multiple service replicas |
| **Object Storage** | **MinIO Java SDK 8.6.0 (S3-Compatible)** | Scalable document and attachment file storage |
| **Testing** | **JUnit 5**, **Mockito**, **AssertJ**, **Testcontainers** | Comprehensive unit, slice, and containerized PostgreSQL integration tests |
| **API Documentation** | **SpringDoc OpenAPI 2.8.16** | Automated OpenAPI 3.0 specification and Swagger UI |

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
├── shared/                                     # Shared Hexagonal Building Blocks & Domain Utilities
│   ├── domain/                                 # Base AggregateRoot, Entity, DomainEvent abstractions
│   ├── application/                            # Standard Port Interfaces (ICommandHandler, IQueryHandler)
│   ├── adapter/                                # S3 Storage, Global Exception Handlers, MDC Filters
│   ├── pagination/                             # Pagination & Sorting Value Objects (PageQuery, PageResult...)
│   └── utils/                                  # Pure Domain String & Data Utilities
└── platform/                                   # Platform Runtime & Technical Infrastructure
    ├── config/                                 # Spring Configuration Wiring (Security, ShedLock, Auditing)
    ├── outbox/                                 # Transactional Outbox Bounded Context (Relay & Schedulers)
    └── idempotency/                            # Idempotent Consumer Bounded Context (Aspect & Deduplication Store)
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
| `GET` | `/api/v1/changes/dashboard` | Snapshot aggregate metrics and recent changes for Change Lead | `ChangeLead` |
| `GET` | `/api/v1/changes/{changeId}` | Get Change details by UUID | `Authenticated` |
| `GET` | `/api/v1/changes/{changeId}/workflow-readiness` | Get read-only workflow readiness projection | `Authenticated` |
| `GET` | `/api/v1/changes/by-key/{key}`| Get Change details by business key (`CHG-YYYYMM-NNNN`) | `Authenticated` |
| `GET` | `/api/v1/changes/ids?clientCampusId={campusId}` | Get active Change IDs by client campus | `CHANGE_SERVICE_INTERNAL_CALLER` |
| `GET` | `/api/v1/changes/ids?ownerCampusId={campusId}` | Get active Change IDs by owner campus | `CHANGE_SERVICE_INTERNAL_CALLER` |
| `PUT` | `/api/v1/changes/{changeId}` | Update Change title, description, or risk assessment | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/team-review` | Start Team Review phase | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/submit-to-review` | Submit Change to Outsourcing Manager | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/complete` | Complete Change after all actions are done | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/cancel` | Cancel Change | `ChangeLead`, `SupplierManager` |
| `DELETE`| `/api/v1/changes/{changeId}` | Soft delete Change | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/restore` | Restore soft-deleted Change | `ChangeLead` |
| `POST` | `/api/v1/changes/restore/bulk` | Restore multiple soft-deleted Changes in bulk | `ChangeLead` |
| `GET` | `/api/v1/changes/deleted` | Paginated search & filter for soft-deleted Changes (Trash) | `ChangeLead` |
| `HEAD` | `/api/v1/changes/{changeId}` | Verify Change existence (service-to-service) | `CHANGE_SERVICE_INTERNAL_CALLER` |

### Action Part Entity Endpoints

Actions represent granular units of implementation within a Change. Every Action is assigned a human-readable, sequential **Action Key** formatted as `<ChangeKey>-ACT-<SequentialNumber>` (e.g. `CHG-202609-0012-ACT-01` through `CHG-202609-0012-ACT-99`), generated atomically using a dedicated PostgreSQL sequence table.

| Method | Path | Description | Required Role |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/changes/{changeId}/actions` | Add a single Action (returns `actionId` & generated `actionKey`) | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/actions/bulk` | Add multiple Actions in bulk (returns `actionIds` & generated `actionKeys`) | `ChangeLead` |
| `GET` | `/api/v1/changes/{changeId}/actions` | Paginated search & list of Actions (supports `keyContains`, `titleContains`, `descriptionContains`, `status`, `hasPendingAssignment`) | `Authenticated` |
| `GET` | `/api/v1/changes/{changeId}/actions/{actionId}` | Get single Action details (including `key`, status, assignment counts) | `Authenticated` |
| `PUT` | `/api/v1/changes/{changeId}/actions/{actionId}` | Update Action title, description, rollback plan | `ChangeLead` |
| `DELETE`| `/api/v1/changes/{changeId}/actions/{actionId}` | Remove single Action from Change | `ChangeLead` |
| `DELETE`| `/api/v1/changes/{changeId}/actions/bulk` | Remove multiple Actions in bulk | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/actions/{actionId}/done` | Mark Action as DONE | `TeamLead` |

### Review Assignment Endpoints

| Method | Path | Description | Required Role |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/changes/{changeId}/actions/{actionId}/team-lead-assignment` | Assign Action to a single Team Lead | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/actions/{actionId}/team-lead-assignment/bulk` | Assign Action to multiple Team Leads in bulk | `ChangeLead` |
| `DELETE`| `/api/v1/changes/{changeId}/actions/{actionId}/team-lead-unassignment` | Unassign a single Team Lead from Action | `ChangeLead` |
| `DELETE`| `/api/v1/changes/{changeId}/actions/{actionId}/team-lead-unassignment/bulk` | Unassign multiple Team Leads in bulk | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/actions/{actionId}/team-lead-replacement` | Replace a rejected Team Lead | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/actions/{actionId}/team-lead-replacement/bulk` | Replace multiple rejected Team Leads in bulk | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/actions/{actionId}/team-lead-decision` | Record Team Lead review decision | `TeamLead` |
| `GET` | `/api/v1/changes/{changeId}/actions/{actionId}/review-assignments` | Filter assignments for Action | `Authenticated` |
| `POST` | `/api/v1/changes/{changeId}/remind-pending-team-lead` | Trigger review reminder notifications | `ChangeLead` |

### Attachment Endpoints

| Method | Path | Description | Required Role |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/changes/{changeId}/attachments` (Multipart) | Upload single attachment file | `ChangeLead` |
| `POST` | `/api/v1/changes/{changeId}/attachments/bulk` (Multipart) | Upload multiple attachment files in bulk | `ChangeLead` |
| `GET` | `/api/v1/changes/{changeId}/attachments` | List attachment metadata for Change | `Authenticated` |
| `GET` | `/api/v1/changes/{changeId}/attachments/{attachmentId}` | Redirect to a 15-minute signed attachment download URL | `Authenticated` |
| `DELETE`| `/api/v1/changes/{changeId}/attachments/{attachmentId}` | Delete single attachment from Change and S3 | `ChangeLead` |
| `DELETE`| `/api/v1/changes/{changeId}/attachments/bulk` | Delete multiple attachments from Change and S3 in bulk | `ChangeLead` |

---

## Event-Driven Architecture (EDA) & Outbox Pattern (UML 2 Sequence Diagram)

The service implements the **Transactional Outbox Pattern** to ensure guaranteed, at-least-once message delivery to Apache Kafka without two-phase commit overhead. The following **UML 2 Sequence Diagram** details the transactional write, asynchronous relay via ShedLock, and idempotent downstream consumption:

```mermaid
sequenceDiagram
    autonumber
    actor CL as ChangeLead
    participant Ctrl as ChangeController (REST Adapter)
    participant Handler as CommandHandler (Application)
    participant Change as Change (Aggregate Root)
    participant DB as PostgreSQL (Aggregate + Outbox)
    participant Job as OutboxPublisherJob (ShedLock)
    participant Kafka as Apache Kafka Broker
    participant Consumer as NotificationService Consumer

    %% Phase 1: Atomic Command & Outbox Persistence
    Note over CL,DB: Phase 1: Transactional Command Execution & Outbox Write
    CL ->>+ Ctrl: POST /api/v1/changes/{id}/team-review
    Ctrl ->>+ Handler: handle(StartTeamReviewCommand)
    Handler ->>+ Change: startTeamReview()
    Change ->> Change: validateActionsReady()
    Change ->> Change: raiseDomainEvents(ChangeSubmittedToReviewEvent)
    Change -->>- Handler: Aggregate Updated
    
    Handler ->>+ DB: BEGIN TRANSACTION
    Handler ->> DB: UPDATE changes SET status = 'TEAM_REVIEW'
    Handler ->> DB: INSERT INTO outbox_events (event_id, event_type, payload, status = 'UNPUBLISHED')
    DB -->>- Handler: COMMIT TRANSACTION (Atomic)
    Handler -->>- Ctrl: Command Result
    Ctrl -->>- CL: 200 OK (Change in TEAM_REVIEW)

    %% Phase 2: Asynchronous Outbox Publishing via Distributed Lock
    Note over Job,Kafka: Phase 2: Outbox Event Polling & Reliable Kafka Publishing
    loop Every 5 Seconds (Distributed Cron with ShedLock)
        Job ->>+ DB: SELECT * FROM outbox_events WHERE status = 'UNPUBLISHED' FOR UPDATE SKIP LOCKED
        DB -->>- Job: List<OutboxEvent> (Unpublished batch)
        
        loop For Each Outbox Record
            Job ->>+ Kafka: Producer.send(topic, partitionKey, payload)
            alt Kafka Broker Ack Received
                Kafka -->> Job: RecordMetadata (Offset & Partition)
                Job ->> DB: UPDATE outbox_events SET status = 'PUBLISHED', published_at = NOW()
            else Kafka Broker Timeout / Failure
                Kafka -->>- Job: RetriableException / Error
                Job ->> Job: Exponential Backoff & Retry on Next Poll
            end
        end
    end

    %% Phase 3: Idempotent Downstream Consumption
    Note over Kafka,Consumer: Phase 3: Downstream Idempotent Event Consumption
    Kafka ->>+ Consumer: Consume IntegrationEvent (EventId, Payload)
    opt Idempotent Deduplication Check
        Consumer ->>+ DB: INSERT INTO idempotent_consumers (event_id, consumer_group)
        alt Duplicate Event (Unique Constraint Violation)
            DB -->> Consumer: DuplicateKeyException
            Consumer ->> Consumer: Skip Execution & Acknowledge Message
        else First-Time Event
            DB -->>- Consumer: Insert Successful
            Consumer ->> Consumer: Process Notification & Send Emails
        end
    end
    Consumer -->>- Kafka: Acknowledge Message Offset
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
