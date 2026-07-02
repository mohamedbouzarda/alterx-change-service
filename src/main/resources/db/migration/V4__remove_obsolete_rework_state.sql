-- Rework is represented by the aggregate and assignment lifecycle itself.
-- Submission timing remains available in emitted event metadata and review-service history.
DROP INDEX IF EXISTS idx_changes_submitted_at;
ALTER TABLE changes DROP COLUMN submitted_at;
ALTER TABLE actions DROP COLUMN unsubmitted_changes;
