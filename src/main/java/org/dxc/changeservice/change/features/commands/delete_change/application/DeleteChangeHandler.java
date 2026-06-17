package org.dxc.changeservice.change.features.commands.delete_change.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.features.commands.delete_change.application.port.in.IDeleteChangeHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;

/**
 * Application handler for the delete change use case.
 *
 * @author SAADEN Yassin
 */
public class DeleteChangeHandler implements IDeleteChangeHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Initializes DeleteChangeHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     */

    public DeleteChangeHandler(IChangeRepository changeRepository,
                               IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(DeleteChangeCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.deletedByChangeLeadId())))
            throw new ForbiddenResourceAccessException("delete change", "change");

        change.delete(ChangeLeadId.of(command.deletedByChangeLeadId()));
        changeRepository.delete(change.getId());
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
