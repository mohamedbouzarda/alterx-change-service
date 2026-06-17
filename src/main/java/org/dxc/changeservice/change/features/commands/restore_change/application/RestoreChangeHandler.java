package org.dxc.changeservice.change.features.commands.restore_change.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.features.commands.restore_change.application.port.in.IRestoreChangeHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;

import java.util.UUID;

/**
 * Application handler for the restore change use case.
 *
 * @author SAADEN Yassin
 */
public class RestoreChangeHandler implements IRestoreChangeHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Initializes RestoreChangeHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     */

    public RestoreChangeHandler(IChangeRepository changeRepository, IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     * @return handler result
     */

    @Override
    public UUID handle(RestoreChangeCommand command) {
        Change change = changeRepository.findRestorableById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.restoredByChangeLeadId())))
            throw new ForbiddenResourceAccessException("restore change", "change");

        change.restore(ChangeLeadId.of(command.restoredByChangeLeadId()));
        changeRepository.saveRestored(change);
        eventPublisher.publishAll(change.pullDomainEvents());
        return change.getId();
    }
}
