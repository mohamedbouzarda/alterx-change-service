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
     * Initializes RemoveActionHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     */

    public RemoveActionHandler(IChangeRepository changeRepository, IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Executes the application request.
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
