package org.dxc.changeservice.platform.outbox.features.commands.cleanup_published_outbox_events.adapter.out.persistence.jdbc;

import org.dxc.changeservice.platform.outbox.features.commands.cleanup_published_outbox_events.adapter.out.persistence.jdbc.CleanupPublishedOutboxEventsJdbc;
import org.dxc.changeservice.testsupport.PostgresJdbcAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CleanupPublishedOutboxEventsJdbc persistence adapter")
@Import(CleanupPublishedOutboxEventsJdbc.class)
class CleanupPublishedOutboxEventsJdbcTest extends PostgresJdbcAdapterTestSupport {

    @Autowired
    private CleanupPublishedOutboxEventsJdbc adapter;

    @Test
    void given_outbox_events_when_cleanup_runs_then_only_old_published_events_are_deleted() {
        Instant cutoff = Instant.parse("2026-05-25T08:00:00Z");
        UUID oldPublishedEventId = insertOutboxEvent(true, cutoff.minusSeconds(60));
        UUID cutoffPublishedEventId = insertOutboxEvent(true, cutoff);
        UUID unpublishedEventId = insertOutboxEvent(false, null);

        int deleted = adapter.cleanupPublishedOutboxEvents(cutoff);

        assertThat(deleted).isEqualTo(1);
        assertThat(outboxEventExists(oldPublishedEventId)).isFalse();
        assertThat(outboxEventExists(cutoffPublishedEventId)).isTrue();
        assertThat(outboxEventExists(unpublishedEventId)).isTrue();
    }

    private UUID insertOutboxEvent(boolean published, Instant publishedAt) {
        UUID id = UUID.randomUUID();
        jdbcTemplate.update("""
                INSERT INTO outbox_events (id, occurred_on, event_type, aggregate_id, payload, published, published_at)
                VALUES (?, CURRENT_TIMESTAMP, 'CHANGE_CREATED', ?, '{}'::jsonb, ?, ?)
                """,
                id,
                UUID.randomUUID(),
                published,
                publishedAt == null ? null : Timestamp.from(publishedAt));
        return id;
    }

    private boolean outboxEventExists(UUID id) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM outbox_events WHERE id = ?)",
                Boolean.class,
                id));
    }
}
