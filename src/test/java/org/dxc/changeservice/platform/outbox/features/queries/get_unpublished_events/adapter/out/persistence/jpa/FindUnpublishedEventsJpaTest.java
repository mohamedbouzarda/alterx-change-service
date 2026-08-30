package org.dxc.changeservice.platform.outbox.features.queries.get_unpublished_events.adapter.out.persistence.jpa;

import org.dxc.changeservice.platform.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.platform.outbox.features.queries.get_unpublished_events.adapter.out.persistence.jpa.FindUnpublishedEventsJpa;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("FindUnpublishedEventsJpa persistence adapter")
@Import(FindUnpublishedEventsJpa.class)
class FindUnpublishedEventsJpaTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private FindUnpublishedEventsJpa adapter;

    @Test
    void given_limit_when_unpublished_events_are_found_then_oldest_unpublished_events_are_returned() {
        UUID firstEventId = insertOutboxEvent(false, Instant.parse("2026-05-25T08:00:00Z"));
        UUID secondEventId = insertOutboxEvent(false, Instant.parse("2026-05-25T09:00:00Z"));
        insertOutboxEvent(false, Instant.parse("2026-05-25T10:00:00Z"));
        insertOutboxEvent(true, Instant.parse("2026-05-25T07:00:00Z"));

        List<OutboxEvent> events = adapter.findUnpublished(2);

        assertThat(events).extracting(OutboxEvent::getId)
                .containsExactly(firstEventId, secondEventId);
    }

    private UUID insertOutboxEvent(boolean published, Instant occurredOn) {
        UUID id = UUID.randomUUID();
        jdbcTemplate.update("""
                INSERT INTO outbox_events (id, occurred_on, event_type, aggregate_id, payload, published, published_at)
                VALUES (?, ?, 'ChangeCreatedEvent', ?, '{}'::jsonb, ?, ?)
                """,
                id,
                Timestamp.from(occurredOn),
                UUID.randomUUID(),
                published,
                published ? Timestamp.from(occurredOn.plusSeconds(60)) : null);
        return id;
    }
}
