-- ============================================================
-- V1: Core domain schema
-- Tables required for the application to serve its primary
-- business function. No infrastructure concerns here.
-- ============================================================

-- Monthly sequence counter used by SequenceChangeKeyGenerator.
-- Must exist before the 'changes' table since the application
-- generates keys before inserting changes.
CREATE TABLE change_monthly_sequence
(
    year_month VARCHAR(6) NOT NULL,
    next_val   INTEGER    NOT NULL DEFAULT 1,
    CONSTRAINT pk_monthly_sequence PRIMARY KEY (year_month)
);

-- ============================================================
-- CHANGES
-- ============================================================
CREATE TABLE changes
(
    id             UUID         NOT NULL,
    version        BIGINT       NOT NULL,
    created_at     TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    updated_at     TIMESTAMP WITHOUT TIME ZONE,
    created_by     VARCHAR(255),
    updated_by     VARCHAR(255),
    deleted_at     TIMESTAMP WITHOUT TIME ZONE,
    deleted_by     VARCHAR(255),
    is_deleted     BOOLEAN      NOT NULL DEFAULT FALSE,
    change_key     VARCHAR(20)  NOT NULL,
    title          VARCHAR(200) NOT NULL,
    description    TEXT,
    status         VARCHAR(50)  NOT NULL,
    probability    VARCHAR(50)  NOT NULL,
    impact_level   VARCHAR(50)  NOT NULL,
    risk_score     INTEGER      NOT NULL,
    risk_level     VARCHAR(50)  NOT NULL,
    change_lead_id VARCHAR(255) NOT NULL,
    submitted_at   TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT pk_changes PRIMARY KEY (id),
    CONSTRAINT uc_changes_change_key UNIQUE (change_key)
);

-- ============================================================
-- ACTIONS
-- ============================================================
CREATE TABLE actions
(
    id            UUID         NOT NULL,
    version       BIGINT       NOT NULL,
    created_at    TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    updated_at    TIMESTAMP WITHOUT TIME ZONE,
    created_by    VARCHAR(255),
    updated_by    VARCHAR(255),
    deleted_at    TIMESTAMP WITHOUT TIME ZONE,
    deleted_by    VARCHAR(255),
    is_deleted    BOOLEAN      NOT NULL DEFAULT FALSE,
    change_id     UUID         NOT NULL,
    title         VARCHAR(200) NOT NULL,
    description   TEXT,
    rollback_plan TEXT,
    status        VARCHAR(50)  NOT NULL,
    unsubmitted_changes BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_actions PRIMARY KEY (id),
    CONSTRAINT fk_actions_on_change
        FOREIGN KEY (change_id) REFERENCES changes (id) ON DELETE CASCADE
);

-- ============================================================
-- ATTACHMENTS
-- ============================================================
CREATE TABLE attachments
(
    id           UUID         NOT NULL,
    version      BIGINT       NOT NULL,
    created_at   TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    updated_at   TIMESTAMP WITHOUT TIME ZONE,
    created_by   VARCHAR(255),
    updated_by   VARCHAR(255),
    deleted_at   TIMESTAMP WITHOUT TIME ZONE,
    deleted_by   VARCHAR(255),
    is_deleted   BOOLEAN      NOT NULL DEFAULT FALSE,
    change_id    UUID         NOT NULL,
    name         VARCHAR(255) NOT NULL,
    extension    VARCHAR(10)  NOT NULL,
    storage_path TEXT         NOT NULL,
    CONSTRAINT pk_attachments PRIMARY KEY (id),
    CONSTRAINT fk_attachments_on_change
        FOREIGN KEY (change_id) REFERENCES changes (id) ON DELETE CASCADE
);

-- ============================================================
-- REVIEW ASSIGNMENTS
-- ============================================================
CREATE TABLE review_assignments
(
    id              UUID         NOT NULL,
    version         BIGINT       NOT NULL,
    created_at      TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    updated_at      TIMESTAMP WITHOUT TIME ZONE,
    created_by      VARCHAR(255),
    updated_by      VARCHAR(255),
    deleted_at      TIMESTAMP WITHOUT TIME ZONE,
    deleted_by      VARCHAR(255),
    is_deleted      BOOLEAN      NOT NULL DEFAULT FALSE,
    action_id             UUID         NOT NULL,
    previous_assignment_id UUID,
    team_lead_id          VARCHAR(255) NOT NULL,
    assigned_at           TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    review_decision       VARCHAR(50),
    reviewed_at           TIMESTAMP WITHOUT TIME ZONE,
    justification         TEXT,
    CONSTRAINT pk_review_assignments PRIMARY KEY (id),
    CONSTRAINT fk_review_assignments_on_action
        FOREIGN KEY (action_id) REFERENCES actions (id) ON DELETE CASCADE,
    CONSTRAINT fk_review_assignments_previous_assignment
        FOREIGN KEY (previous_assignment_id)
            REFERENCES review_assignments (id)
            ON DELETE SET NULL
);

CREATE UNIQUE INDEX uq_review_assignments_previous_assignment
    ON review_assignments (previous_assignment_id)
    WHERE previous_assignment_id IS NOT NULL;
