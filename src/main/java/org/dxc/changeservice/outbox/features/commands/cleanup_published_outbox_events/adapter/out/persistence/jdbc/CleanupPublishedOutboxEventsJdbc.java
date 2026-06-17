package org.dxc.changeservice.outbox.features.commands.cleanup_published_outbox_events.adapter.out.persistence.jdbc;

import org.dxc.changeservice.outbox.features.commands.cleanup_published_outbox_events.application.port.out.ICleanupPublishedOutboxEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
/**
 * Outbound adapter supporting the cleanup published outbox events feature.
 *
 * @author SAADEN Yassin
 */

@Repository
public class CleanupPublishedOutboxEventsJdbc implements ICleanupPublishedOutboxEvents {

    private static final Logger log = LoggerFactory.getLogger(CleanupPublishedOutboxEventsJdbc.class);

    private final JdbcTemplate jdbcTemplate;
    /**
     * Initializes CleanupPublishedOutboxEventsJdbc with its required collaborators.
     *
     * @param jdbcTemplate jdbc template
     */

    public CleanupPublishedOutboxEventsJdbc(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    /**
     * Removes published outbox events older than the retention cutoff.
     *
     * @param cutoff cutoff
     * @return result
     */

    @Override
    public int cleanupPublishedOutboxEvents(Instant cutoff) {
        int deleted = jdbcTemplate.update("""
                DELETE FROM outbox_events
                WHERE published = TRUE
                  AND published_at IS NOT NULL
                  AND published_at < ?
                """, Timestamp.from(cutoff));
        log.info("Deleted {} published outbox event(s) before cutoff={}", deleted, cutoff);
        return deleted;
    }
}
