package org.dxc.changeservice.change.features.commands.remove_action.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.features.commands.remove_action.application.port.in.IRemoveActionHandler;

/**
 * Application handler for the remove action use case.
 *
 * @author SAADEN Yassin
 */
public class RemoveActionHandler implements IRemoveActionHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Creates a RemoveActionHandler instance.
     *
     * @param changeRepository change repository value
     * @param eventPublisher event publisher value
     */

    public RemoveActionHandler(IChangeRepository changeRepository, IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Handles the use-case request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(RemoveActionCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("remove action", "change");

        change.removeAction(command.actionId());
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
