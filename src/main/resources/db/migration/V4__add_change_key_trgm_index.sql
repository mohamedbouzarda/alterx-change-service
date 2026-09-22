-- ============================================================
-- V4: Trigram index for Change Key autocomplete and filtering
-- Enables fast GIN trigram substring (ILIKE '%...%') scans on change_key.
-- ============================================================

CREATE INDEX IF NOT EXISTS idx_changes_key_trgm
    ON changes USING gin (lower(change_key) gin_trgm_ops);
