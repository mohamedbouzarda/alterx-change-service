package org.dxc.changeservice.platform.outbox.adapter.out.persistence.jpa.mapper;

import org.dxc.changeservice.platform.outbox.adapter.out.persistence.jpa.entities.OutboxEventJpaEntity;
import org.dxc.changeservice.platform.outbox.adapter.out.persistence.jpa.mapper.OutboxEventMapper;
import org.dxc.changeservice.platform.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.AggregateId;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.EventType;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.OccurredOn;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.Payload;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Outbox event JPA mapper")
class OutboxEventMapperTest {

    @Test
    void given_outbox_event_domain_when_mapped_to_jpa_then_all_fields_are_copied() {
        UUID id = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();
        Instant occurredOn = Instant.parse("2026-05-25T08:00:00Z");
        OutboxEvent domain = OutboxEvent.create(
                id,
                EventType.of("ChangeCreatedEvent"),
                AggregateId.of(aggregateId),
                Payload.of("{\"event\":\"created\"}"),
                OccurredOn.of(occurredOn));

        OutboxEventJpaEntity jpa = OutboxEventMapper.toJpa(domain);

        assertThat(jpa.getId()).isEqualTo(id);
        assertThat(jpa.getAggregateId()).isEqualTo(aggregateId);
        assertThat(jpa.getEventType()).isEqualTo("ChangeCreatedEvent");
        assertThat(jpa.getPayload()).isEqualTo("{\"event\":\"created\"}");
        assertThat(jpa.isPublished()).isFalse();
    }

    @Test
    void given_outbox_event_jpa_when_mapped_to_domain_then_all_fields_are_reconstituted() {
        UUID id = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();
        Instant occurredOn = Instant.parse("2026-05-25T08:00:00Z");
        Instant publishedAt = Instant.parse("2026-05-25T09:00:00Z");
        OutboxEventJpaEntity jpa = OutboxEventJpaEntity.builder()
                .id(id)
                .aggregateId(aggregateId)
                .eventType("ChangeStartedEvent")
                .payload("{}")
                .occurredOn(occurredOn)
                .published(true)
                .publishedAt(publishedAt)
                .build();

        OutboxEvent domain = OutboxEventMapper.toDomain(jpa);

        assertThat(domain.getId()).isEqualTo(id);
        assertThat(domain.getAggregateId().value()).isEqualTo(aggregateId);
        assertThat(domain.getEventType().value()).isEqualTo("ChangeStartedEvent");
        assertThat(domain.isPublished()).isTrue();
        assertThat(domain.getPublishedAt()).isEqualTo(publishedAt);
    }

    @Test
    void given_existing_jpa_when_update_from_domain_then_jpa_fields_are_replaced() {
        UUID aggregateId = UUID.randomUUID();
        OutboxEvent domain = OutboxEvent.create(
                UUID.randomUUID(),
                EventType.of("ChangeCompletedEvent"),
                AggregateId.of(aggregateId),
                Payload.of("{\"done\":true}"),
                OccurredOn.of(Instant.parse("2026-05-25T08:00:00Z")));
        domain.markPublished();
        OutboxEventJpaEntity jpa = OutboxEventJpaEntity.builder()
                .id(domain.getId())
                .eventType("OldEvent")
                .aggregateId(UUID.randomUUID())
                .payload("{}")
                .occurredOn(Instant.parse("2026-05-24T08:00:00Z"))
                .published(false)
                .build();

        OutboxEventMapper.updateJpaEntity(domain, jpa);

        assertThat(jpa.getEventType()).isEqualTo("ChangeCompletedEvent");
        assertThat(jpa.getAggregateId()).isEqualTo(aggregateId);
        assertThat(jpa.getPayload()).isEqualTo("{\"done\":true}");
        assertThat(jpa.isPublished()).isTrue();
        assertThat(jpa.getPublishedAt()).isNotNull();
    }
}
