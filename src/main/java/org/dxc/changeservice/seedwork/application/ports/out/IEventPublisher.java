package org.dxc.changeservice.seedwork.application.ports.out;

import org.dxc.changeservice.seedwork.domain.events.IDomainEvent;

import java.util.List;

/**
 * Output port: dispatches domain events to the message broker (Kafka).
 */
public interface IEventPublisher {
    void publishAll(List<IDomainEvent> events);
}
