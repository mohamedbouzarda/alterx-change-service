package org.dxc.changeservice.change.features.commands.mark_action_as_done.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.features.commands.mark_action_as_done.application.port.in.IMarkActionAsDoneHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;

/**
 * Application handler for the mark action as done use case.
 *
 * @author SAADEN Yassin
 */
public class MarkActionAsDoneHandler implements IMarkActionAsDoneHandler {

    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Creates a MarkActionAsDoneHandler instance.
     *
     * @param changeRepository change repository value
     * @param eventPublisher event publisher value
     */

    public MarkActionAsDoneHandler(IChangeRepository changeRepository,
                                   IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Handles the use-case request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(MarkActionAsDoneCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        // Domain guard: Change must be IN_PROGRESS, Action must be IN_PROGRESS
        change.markActionAsDone(command.actionId(), TeamLeadId.of(command.teamLeadId()));

        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}