package org.dxc.changeservice.platform.outbox.adapter.out.persistence.jpa;

import org.dxc.changeservice.platform.outbox.adapter.out.persistence.jpa.OutboxEventJpaRepositoryAdapter;
import org.dxc.changeservice.platform.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.AggregateId;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.EventType;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.OccurredOn;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.Payload;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("OutboxEventJpaRepositoryAdapter persistence adapter")
@Import(OutboxEventJpaRepositoryAdapter.class)
class OutboxEventJpaRepositoryAdapterTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private OutboxEventJpaRepositoryAdapter adapter;

    @Test
    void given_new_event_when_saved_then_entity_is_inserted_and_domain_is_returned() {
        OutboxEvent event = event(Payload.of("{\"event\":\"created\"}"));

        OutboxEvent saved = adapter.save(event);

        assertThat(saved.getId()).isEqualTo(event.getId());
        assertThat(adapter.findById(event.getId())).isPresent();
    }

    @Test
    void given_existing_event_when_saved_then_existing_entity_is_updated() {
        OutboxEvent event = event(Payload.of("{\"event\":\"created\"}"));
        adapter.save(event);
        Instant beforePublishing = Instant.now();
        event.markPublished();

        OutboxEvent saved = adapter.save(event);

        assertThat(saved.isPublished()).isTrue();
        assertThat(adapter.findById(event.getId()))
                .isPresent()
                .get()
                .satisfies(found -> {
                    assertThat(found.isPublished()).isTrue();
                    assertThat(found.getPublishedAt()).isAfterOrEqualTo(beforePublishing);
                });
    }

    private static OutboxEvent event(Payload payload) {
        return OutboxEvent.create(
                UUID.randomUUID(),
                EventType.of("ChangeCreatedEvent"),
                AggregateId.of(UUID.randomUUID()),
                payload,
                OccurredOn.of(Instant.parse("2026-05-25T08:00:00Z"))
        );
    }
}
