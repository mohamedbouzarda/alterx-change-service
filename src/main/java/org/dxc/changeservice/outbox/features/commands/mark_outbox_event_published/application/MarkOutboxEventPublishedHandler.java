package org.dxc.changeservice.outbox.features.commands.mark_outbox_event_published.application;

import org.dxc.changeservice.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.outbox.domain.repository.IOutboxEventRepository;
import org.dxc.changeservice.outbox.features.commands.mark_outbox_event_published.application.port.in.IMarkOutboxEventPublishedHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;

/**
 * Application handler for the mark outbox event published use case.
 *
 * @author SAADEN Yassin
 */
public class MarkOutboxEventPublishedHandler implements IMarkOutboxEventPublishedHandler {
    private final IOutboxEventRepository outboxEventRepository;
    /**
     * Creates a MarkOutboxEventPublishedHandler instance.
     *
     * @param outboxEventRepository outbox event repository value
     */

    public MarkOutboxEventPublishedHandler(IOutboxEventRepository outboxEventRepository) {
        this.outboxEventRepository = outboxEventRepository;
    }
    /**
     * Handles the use-case request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(MarkOutboxEventPublishedCommand command) {
        OutboxEvent outboxEvent = outboxEventRepository.findById(command.outboxEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Outbox event", command.outboxEventId()));
        outboxEvent.markPublished();
        outboxEventRepository.save(outboxEvent);
    }
}
