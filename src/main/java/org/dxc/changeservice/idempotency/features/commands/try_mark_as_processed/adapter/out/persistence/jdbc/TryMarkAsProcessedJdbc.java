package org.dxc.changeservice.idempotency.features.commands.try_mark_as_processed.adapter.out.persistence.jdbc;

import org.dxc.changeservice.idempotency.features.commands.try_mark_as_processed.application.port.out.ITryMarkAsProcessed;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
/**
 * Outbound adapter supporting the try mark as processed jdbc write model feature.
 * <p>
 * Idempotency implementation using the DB primary key constraint as a concurrency guard.
 * <p>
 * RACE CONDITION SAFETY:
 * Two pods may try to mark the same message simultaneously under load.
 * PostgreSQL's atomic INSERT ... ON CONFLICT DO NOTHING lets exactly one insert
 * succeed while all duplicate attempts return zero affected rows.
 * <p>
 * PROPAGATION: REQUIRES_NEW isolates the idempotency INSERT from the caller's transaction.
 * This ensures the mark persists even if the outer transaction rolls back for a non-business
 * reason, preventing ghost re-processing.
 *
 * @author SAADEN Yassin
 */

@Repository
public class TryMarkAsProcessedJdbc implements ITryMarkAsProcessed {

    private final JdbcTemplate jdbcTemplate;
/**
 * Contract for try mark as processed jdbc.
 */

    public TryMarkAsProcessedJdbc(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    /**
     * Attempts to reserve an idempotency key for processing.
     *
     * @param messageId message id value
     * @return result
     */

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean tryMarkAsProcessed(String messageId) {
        int insertedRows = jdbcTemplate.update("""
                INSERT INTO processed_messages (message_id, processed_at)
                VALUES (?, ?)
                ON CONFLICT (message_id) DO NOTHING
                """, messageId, Timestamp.from(Instant.now()));
        return insertedRows == 0;
    }
}
