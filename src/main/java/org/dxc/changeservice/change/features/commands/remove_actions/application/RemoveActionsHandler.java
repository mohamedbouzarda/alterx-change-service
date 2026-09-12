package org.dxc.changeservice.change.features.commands.remove_actions.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.features.commands.remove_actions.application.port.in.IRemoveActionsHandler;
import org.dxc.changeservice.shared.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;

import java.util.UUID;

/**
 * Application handler for removing multiple change actions in bulk.
 */
public class RemoveActionsHandler implements IRemoveActionsHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;

    public RemoveActionsHandler(IChangeRepository changeRepository, IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void handle(RemoveActionsCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("remove actions", "change");

        change.removeActions(command.actionIds().toArray(new UUID[0]));
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
