package org.dxc.changeservice.platform.outbox.domain.entities;

import org.dxc.changeservice.platform.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.AggregateId;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.EventType;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.OccurredOn;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.Payload;
import org.dxc.changeservice.shared.domain.exceptions.InvalidEntityStateTransitionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("OutboxEvent entity")
class OutboxEventTest {

    @Test
    void given_new_outbox_event_when_created_then_it_is_unpublished() {
        UUID id = UUID.randomUUID();
        Instant occurredAt = Instant.parse("2026-05-25T08:00:00Z");

        OutboxEvent event = OutboxEvent.create(
                id,
                EventType.of("ChangeCreatedEvent"),
                AggregateId.of(UUID.randomUUID()),
                Payload.of("{}"),
                OccurredOn.of(occurredAt)
        );

        assertThat(event.getId()).isEqualTo(id);
        assertThat(event.isPublished()).isFalse();
        assertThat(event.getPublishedAt()).isNull();
        assertThat(event.getOccurredOn()).isEqualTo(OccurredOn.of(occurredAt));
    }

    @Test
    void given_unpublished_outbox_event_when_marked_published_then_published_flag_and_timestamp_are_set() {
        OutboxEvent event = outboxEvent();

        event.markPublished();

        assertThat(event.isPublished()).isTrue();
        assertThat(event.getPublishedAt()).isNotNull();
    }

    @Test
    void given_published_outbox_event_when_marked_published_again_then_transition_is_rejected() {
        OutboxEvent event = outboxEvent();
        event.markPublished();

        assertThatThrownBy(event::markPublished)
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessage("Event already published");
    }

    @Test
    void given_reconstituted_outbox_event_when_fields_are_read_then_persisted_values_are_preserved() {
        UUID id = UUID.randomUUID();
        Instant occurredAt = Instant.parse("2026-05-25T08:00:00Z");
        Instant publishedAt = Instant.parse("2026-05-25T08:01:00Z");

        OutboxEvent event = OutboxEvent.reconstitute(
                id,
                EventType.of("ChangeStartedEvent"),
                AggregateId.of("aggregate-1"),
                Payload.of("{\"ok\":true}"),
                OccurredOn.of(occurredAt),
                true,
                publishedAt
        );

        assertThat(event.getId()).isEqualTo(id);
        assertThat(event.isPublished()).isTrue();
        assertThat(event.getPublishedAt()).isEqualTo(publishedAt);
        assertThat(event.getEventType()).isEqualTo(EventType.of("ChangeStartedEvent"));
        assertThat(event.getAggregateId()).isEqualTo(AggregateId.of("aggregate-1"));
        assertThat(event.getPayload()).isEqualTo(Payload.of("{\"ok\":true}"));
    }

    private static OutboxEvent outboxEvent() {
        return OutboxEvent.create(
                UUID.randomUUID(),
                EventType.of("ChangeCreatedEvent"),
                AggregateId.of(UUID.randomUUID()),
                Payload.of("{}"),
                OccurredOn.of(Instant.now())
        );
    }
}
