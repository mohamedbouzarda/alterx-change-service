ALTER TABLE changes
    ADD COLUMN change_client_campus_id VARCHAR(255);

UPDATE changes
SET change_client_campus_id = 'LEGACY_UNKNOWN'
WHERE change_client_campus_id IS NULL;

ALTER TABLE changes
    ALTER COLUMN change_client_campus_id SET NOT NULL;
