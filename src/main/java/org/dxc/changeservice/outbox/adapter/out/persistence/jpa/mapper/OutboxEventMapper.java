package org.dxc.changeservice.outbox.adapter.out.persistence.jpa.mapper;

import org.dxc.changeservice.outbox.adapter.out.persistence.jpa.entities.OutboxEventJpaEntity;
import org.dxc.changeservice.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.outbox.domain.valueobjects.AggregateId;
import org.dxc.changeservice.outbox.domain.valueobjects.EventType;
import org.dxc.changeservice.outbox.domain.valueobjects.OccurredOn;
import org.dxc.changeservice.outbox.domain.valueobjects.Payload;

import java.util.UUID;

/**
 * Maps outbox event mapper data between layers.
 */
public final class OutboxEventMapper {

    /**
     * Handles the update jpa entity request.
     *
     * @param domain domain value
     * @param existingJpa existing jpa value
     */
    public static void updateJpaEntity(OutboxEvent domain, OutboxEventJpaEntity existingJpa) {
        existingJpa.setEventType(domain.getEventType().value());
        existingJpa.setAggregateId(UUID.fromString(domain.getAggregateId().value().toString()));
        existingJpa.setOccurredOn(domain.getOccurredOn().value());
        existingJpa.setPayload(domain.getPayload().value());
        existingJpa.setPublished(domain.isPublished());
        existingJpa.setPublishedAt(domain.getPublishedAt());
    }

    /**
     * Maps the domain model to the JPA representation.
     *
     * @param domain domain value
     * @return mapped value
     */
    public static OutboxEventJpaEntity toJpa(OutboxEvent domain) {
        return OutboxEventJpaEntity.builder()
                .id(domain.getId())
                .eventType(domain.getEventType().value())
                .aggregateId(UUID.fromString(domain.getAggregateId().value().toString()))
                .occurredOn(domain.getOccurredOn().value())
                .payload(domain.getPayload().value())
                .published(domain.isPublished())
                .publishedAt(domain.getPublishedAt())
                .build();
    }

    /**
     * Maps the persistence model back to the domain model.
     *
     * @param jpa jpa value
     * @return mapped value
     */
    public static OutboxEvent toDomain(OutboxEventJpaEntity jpa) {
        return OutboxEvent.reconstitute(
                jpa.getId(),
                EventType.of(jpa.getEventType()),
                AggregateId.of(jpa.getAggregateId()),
                Payload.of(jpa.getPayload()),
                OccurredOn.of(jpa.getOccurredOn()),
                jpa.isPublished(),
                jpa.getPublishedAt()
        );
    }


}
