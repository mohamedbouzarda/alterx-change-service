package org.dxc.changeservice.idempotency.features.commands.cleanup_processed_messages.adapter.out.persistence.jdbc;

import org.dxc.changeservice.idempotency.features.commands.cleanup_processed_messages.application.port.out.ICleanupProcessedMessages;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
/**
 * Outbound adapter supporting the cleanup processed messages feature.
 *
 * @author SAADEN Yassin
 */

@Repository
public class CleanupProcessedMessagesJdbc implements ICleanupProcessedMessages {

    private static final Logger log = LoggerFactory.getLogger(CleanupProcessedMessagesJdbc.class);

    private final JdbcTemplate jdbcTemplate;
    /**
     * Initializes CleanupProcessedMessagesJdbc with its required collaborators.
     *
     * @param jdbcTemplate jdbc template
     */

    public CleanupProcessedMessagesJdbc(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    /**
     * Deletes processed message records before the cutoff instant.
     *
     * @param cutoff cutoff
     * @return result
     */

    @Override
    public int cleanupProcessedMessagesBefore(Instant cutoff) {
        int deleted = jdbcTemplate.update("""
                DELETE FROM processed_messages
                WHERE processed_at < ?
                """, Timestamp.from(cutoff));
        log.info("Deleted {} processed message idempotency record(s) before cutoff={}", deleted, cutoff);
        return deleted;
    }
}
