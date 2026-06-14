package org.dxc.changeservice.seedwork.domain.events;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AbstractDomainEvent domain primitive")
class AbstractDomainEventTest {

    @Test
    void given_domain_event_when_created_then_event_id_aggregate_id_and_occurred_on_are_available() {
        UUID aggregateId = UUID.randomUUID();
        Instant occurredOn = Instant.parse("2026-05-25T08:00:00Z");

        TestDomainEvent event = new TestDomainEvent(aggregateId, occurredOn);

        assertThat(event.getEventId()).isNotNull();
        assertThat(event.getAggregateRootId()).isEqualTo(aggregateId);
        assertThat(event.getOccurredOn()).isEqualTo(occurredOn);
    }

    private static class TestDomainEvent extends AbstractDomainEvent {
        private TestDomainEvent(Object aggregateRootId, Instant occurredOn) {
            super(aggregateRootId, occurredOn);
        }
    }
}
