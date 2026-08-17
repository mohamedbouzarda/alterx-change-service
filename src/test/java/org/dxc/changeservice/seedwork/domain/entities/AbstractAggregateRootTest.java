package org.dxc.changeservice.seedwork.domain.entities;

import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;
import org.dxc.changeservice.seedwork.domain.events.IDomainEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AbstractAggregateRoot domain primitive")
class AbstractAggregateRootTest {

    @Test
    void given_aggregate_with_domain_events_when_events_are_pulled_then_snapshot_is_returned_and_store_is_cleared() {
        TestAbstractAggregate aggregate = new TestAbstractAggregate(UUID.randomUUID());
        TestDomainEvent first = new TestDomainEvent(aggregate.getId(), Instant.now());
        TestDomainEvent second = new TestDomainEvent(aggregate.getId(), Instant.now());
        aggregate.raiseDomainEvents(first, second);

        List<IDomainEvent> events = aggregate.pullDomainEvents();

        assertThat(events).containsExactly(first, second);
        assertThat(aggregate.pullDomainEvents()).isEmpty();
    }

    @Test
    void given_aggregate_with_domain_event_when_event_is_removed_by_id_then_it_is_no_longer_present() {
        TestAbstractAggregate aggregate = new TestAbstractAggregate(UUID.randomUUID());
        TestDomainEvent event = new TestDomainEvent(aggregate.getId(), Instant.now());
        aggregate.raiseDomainEvents(event);

        aggregate.removeDomainEventById(event.getEventId());

        assertThat(aggregate.containsDomainEvent(event.getEventId())).isFalse();
        assertThat(aggregate.getDomainEventById(event.getEventId())).isEmpty();
    }

    @Test
    void given_duplicate_event_id_when_events_are_raised_then_later_event_replaces_earlier_event() {
        TestAbstractAggregate aggregate = new TestAbstractAggregate(UUID.randomUUID());
        FixedIdDomainEvent first = new FixedIdDomainEvent(aggregate.getId(), Instant.parse("2026-05-25T08:00:00Z"));
        FixedIdDomainEvent second = new FixedIdDomainEvent(aggregate.getId(), Instant.parse("2026-05-25T09:00:00Z"));

        aggregate.raiseDomainEvents(first, second);

        assertThat(aggregate.pullDomainEvents()).containsExactly(second);
    }

    private static final class TestAbstractAggregate extends AbstractAggregateRoot<UUID> {
        private TestAbstractAggregate(UUID id) {
            super(id);
        }
    }

    private static class TestDomainEvent extends AbstractDomainEvent {
        private TestDomainEvent(Object aggregateRootId, Instant occurredOn) {
            super(aggregateRootId, occurredOn);
        }
    }

    private static final class FixedIdDomainEvent implements IDomainEvent {
        private static final UUID EVENT_ID = UUID.randomUUID();
        private final Object aggregateRootId;
        private final Instant occurredOn;

        private FixedIdDomainEvent(Object aggregateRootId, Instant occurredOn) {
            this.aggregateRootId = aggregateRootId;
            this.occurredOn = occurredOn;
        }

        @Override
        public UUID getEventId() {
            return EVENT_ID;
        }

        @Override
        public Instant getOccurredOn() {
            return occurredOn;
        }

        @Override
        public Object getAggregateRootId() {
            return aggregateRootId;
        }
    }
}
