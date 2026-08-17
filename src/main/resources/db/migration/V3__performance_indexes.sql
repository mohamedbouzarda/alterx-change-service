-- ============================================================
-- V3: Performance indexes
-- Added separately because:
-- 1. Indexes are non-destructive and reversible via DROP INDEX.
-- 2. They can be created CONCURRENTLY on a live database
--    without blocking writes (add CONCURRENTLY keyword if needed).
-- 3. Their risk profile is different from schema changes.
-- ============================================================

-- Enable trigram extension for full-text ILIKE search.
-- pg_trgm allows efficient LIKE '%value%' via GIN indexes.
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- ── changes ──────────────────────────────────────────────────

-- 1. Index for the nightly Hard Delete job.
-- This index ONLY includes deleted rows, keeping it extremely small and fast.
CREATE INDEX IF NOT EXISTS idx_changes_deleted_at
    ON changes (deleted_at)
    WHERE is_deleted = true;

-- Status filter: used by findByStatus and filter queries
CREATE INDEX IF NOT EXISTS idx_changes_status
    ON changes (status);

-- Change Lead scoped visibility filters.
CREATE INDEX IF NOT EXISTS idx_changes_change_lead_id
    ON changes (change_lead_id);

-- Risk filters
CREATE INDEX IF NOT EXISTS idx_changes_risk_level
    ON changes (risk_level);

CREATE INDEX IF NOT EXISTS idx_changes_risk_score
    ON changes (risk_score);

CREATE INDEX IF NOT EXISTS idx_changes_probability
    ON changes (probability);

CREATE INDEX IF NOT EXISTS idx_changes_impact_level
    ON changes (impact_level);

-- Campus filters
CREATE INDEX IF NOT EXISTS idx_changes_client_campus_id
    ON changes (client_campus_id);

CREATE INDEX IF NOT EXISTS idx_changes_owner_campus_id
    ON changes (owner_campus_id);

-- Date range filters
CREATE INDEX IF NOT EXISTS idx_changes_created_at
    ON changes (created_at DESC);

-- Full-text search on title and description via pg_trgm
CREATE INDEX IF NOT EXISTS idx_changes_title_trgm
    ON changes USING gin (lower(title) gin_trgm_ops);

CREATE INDEX IF NOT EXISTS idx_changes_description_trgm
    ON changes USING gin (lower(description) gin_trgm_ops);

-- ── actions ──────────────────────────────────────────────────

CREATE INDEX IF NOT EXISTS idx_actions_change_id
    ON actions (change_id);

CREATE INDEX IF NOT EXISTS idx_actions_status
    ON actions (status);

CREATE INDEX IF NOT EXISTS idx_actions_created_at
    ON actions (created_at DESC);

CREATE INDEX IF NOT EXISTS idx_actions_title_trgm
    ON actions USING gin (lower(title) gin_trgm_ops);

-- ── attachments ──────────────────────────────────────────────

CREATE INDEX IF NOT EXISTS idx_attachments_change_id
    ON attachments (change_id);

CREATE INDEX IF NOT EXISTS idx_attachments_extension
    ON attachments (extension);

CREATE INDEX IF NOT EXISTS idx_attachments_name_trgm
    ON attachments USING gin (lower(name) gin_trgm_ops);

-- ── review_assignments ────────────────────────────────────────

CREATE INDEX IF NOT EXISTS idx_review_assignments_action_id
    ON review_assignments (action_id);

-- Composite partial index: pending assignments by team lead.
-- Covers current TeamLead assignment visibility and expired-assignment scans.
CREATE INDEX IF NOT EXISTS idx_review_assignments_team_lead_pending
    ON review_assignments (team_lead_id, review_decision)
    WHERE review_decision IS NULL;

-- SLA timeout job: filters by assigned_at < cutoff
CREATE INDEX IF NOT EXISTS idx_review_assignments_assigned_at
    ON review_assignments (assigned_at)
    WHERE review_decision IS NULL;

CREATE INDEX IF NOT EXISTS idx_review_assignments_decision
    ON review_assignments (review_decision);

-- ── outbox ───────────────────────────────────────────────────

-- Partial index on unpublished rows only.
-- Stays tiny and fast because published rows are excluded.
CREATE INDEX IF NOT EXISTS idx_outbox_unpublished
    ON outbox_events (occurred_on ASC)
    WHERE published = FALSE;

-- ── idempotency ──────────────────────────────────────────────

CREATE INDEX IF NOT EXISTS idx_processed_messages_processed_at
    ON processed_messages (processed_at);
