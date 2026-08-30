package org.dxc.changeservice.shared.application.ports.out;

import org.dxc.changeservice.shared.domain.events.IDomainEvent;

import java.util.List;

/**
 * Output port: dispatches domain events to the message broker (Kafka).
 */
public interface IEventPublisher {
    /**
     * Publishes all domain events raised by an aggregate.
     *
     * @param events domain events to publish
     */
    void publishAll(List<IDomainEvent> events);
}
