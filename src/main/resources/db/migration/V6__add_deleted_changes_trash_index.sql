-- Supports each Change Lead's Trash query, ordered and filtered by deletion time.
CREATE INDEX IF NOT EXISTS idx_changes_deleted_lead_deleted_at
    ON changes (change_lead_id, deleted_at DESC, id)
    WHERE is_deleted = true;
