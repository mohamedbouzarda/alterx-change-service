-- ============================================================
-- V5: Add human-readable Action Key to actions table and action sequence table
-- Format: <ChangeKey>-ACT-<SequentialNumber> (e.g. CHG-202609-0018-ACT-01)
-- ============================================================

ALTER TABLE actions ADD COLUMN action_key VARCHAR(30);

-- Backfill existing actions using change_key and ROW_NUMBER() partitioned by change_id
WITH numbered_actions AS (
    SELECT a.id,
           c.change_key || '-ACT-' || LPAD(ROW_NUMBER() OVER (PARTITION BY a.change_id ORDER BY a.created_at, a.id)::TEXT, 2, '0') AS generated_key
    FROM actions a
    JOIN changes c ON a.change_id = c.id
)
UPDATE actions a
SET action_key = na.generated_key
FROM numbered_actions na
WHERE a.id = na.id
  AND a.action_key IS NULL;

ALTER TABLE actions ALTER COLUMN action_key SET NOT NULL;
ALTER TABLE actions ADD CONSTRAINT uc_actions_action_key UNIQUE (action_key);
CREATE INDEX IF NOT EXISTS idx_actions_action_key ON actions (action_key);

-- Trigram index for Action Key autocomplete and substring filtering
CREATE INDEX IF NOT EXISTS idx_actions_key_trgm
    ON actions USING gin (lower(action_key) gin_trgm_ops);

-- Sequence table for generating sequential action numbers per change
CREATE TABLE IF NOT EXISTS change_action_sequence
(
    change_key VARCHAR(15) NOT NULL,
    next_val   INTEGER     NOT NULL DEFAULT 1,
    CONSTRAINT pk_change_action_sequence PRIMARY KEY (change_key)
);

-- Initialize sequence values for existing changes with actions
INSERT INTO change_action_sequence (change_key, next_val)
SELECT c.change_key,
       COALESCE(MAX(SUBSTRING(a.action_key FROM '-ACT-([0-9]+)$')::INTEGER), 0) + 1
FROM changes c
JOIN actions a ON a.change_id = c.id
GROUP BY c.change_key
ON CONFLICT (change_key) DO NOTHING;
