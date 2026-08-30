package org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.application;

import org.dxc.changeservice.platform.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.platform.outbox.domain.repository.IOutboxEventRepository;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.AggregateId;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.EventType;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.OccurredOn;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.Payload;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.application.port.in.ICreateOutboxEventHandler;

import java.util.UUID;

/**
 * Application handler for the create outbox event use case.
 *
 */
public class CreateOutboxEventHandler implements ICreateOutboxEventHandler {
    IOutboxEventRepository outboxEventRepository;

    public CreateOutboxEventHandler(IOutboxEventRepository outboxEventRepository) {
        this.outboxEventRepository = outboxEventRepository;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     * @return handler result
     */
    @Override
    public UUID handle(CreateOutboxEventCommand command) {
        OutboxEvent outboxEvent = OutboxEvent.create(
                command.id(),
                EventType.of(command.eventType()),
                AggregateId.of(command.aggregateId()),
                Payload.of(command.payload()),
                OccurredOn.of(command.occurredOn())
        );
        OutboxEvent saved = outboxEventRepository.save(outboxEvent);
        return saved.getId();
    }
}
