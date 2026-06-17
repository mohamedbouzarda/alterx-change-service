package org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.application.port.in.IMarkChangeAsScheduledHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;

/**
 * Application handler for the mark change as scheduled use case.
 *
 * @author SAADEN Yassin
 */
public class MarkChangeAsScheduledHandler implements IMarkChangeAsScheduledHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Initializes MarkChangeAsScheduledHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     */

    public MarkChangeAsScheduledHandler(IChangeRepository changeRepository, IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(MarkChangeAsScheduledCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));
        change.markAsScheduled(command.externalScheduleId());
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
