-- ============================================================
-- V2: Infrastructure schema
-- Operational tables required for horizontal scaling,
-- reliable messaging, and idempotent consumption.
-- None of these tables store business data.
-- ============================================================

-- ShedLock: distributed lock table.
-- Required by ShedLockConfig to prevent duplicate execution
-- of @Scheduled jobs across multiple pods.
-- Without this table the application will fail to start.
CREATE TABLE shedlock
(
    name       VARCHAR(64)  NOT NULL,
    lock_until TIMESTAMP    NOT NULL,
    locked_at  TIMESTAMP    NOT NULL,
    locked_by  VARCHAR(255) NOT NULL,
    CONSTRAINT pk_shedlock PRIMARY KEY (name)
);

-- Outbox: transactional outbox pattern.
-- Events are written here atomically with domain changes,
-- then relayed to Kafka by KafkaOutboxPublisher.
-- The 'published' column tracks relay status.
CREATE TABLE outbox_events
(
    id           UUID         NOT NULL,
    occurred_on  TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    event_type   VARCHAR(255) NOT NULL,
    aggregate_id UUID         NOT NULL,
    payload      JSONB        NOT NULL,
    published    BOOLEAN      NOT NULL DEFAULT FALSE,
    published_at TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT pk_outbox_events PRIMARY KEY (id)
);

-- Idempotency store: prevents duplicate processing of
-- Kafka messages on consumer retry or rebalance.
-- message_id = Kafka message key or a business correlation ID.
CREATE TABLE processed_messages
(
    message_id   VARCHAR(255) NOT NULL,
    processed_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    CONSTRAINT pk_processed_messages PRIMARY KEY (message_id)
);