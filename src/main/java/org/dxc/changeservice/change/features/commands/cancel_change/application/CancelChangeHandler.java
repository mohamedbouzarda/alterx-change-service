package org.dxc.changeservice.change.features.commands.cancel_change.application;

import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;
import org.dxc.changeservice.change.features.commands.cancel_change.application.port.in.ICancelChangeHandler;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;

/**
 * Application handler for the cancel change use case.
 *
 * @author SAADEN Yassin
 */
public class CancelChangeHandler implements ICancelChangeHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Initializes CancelChangeHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     */

    public CancelChangeHandler(IChangeRepository changeRepository,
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
    public void handle(CancelChangeCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.cancelledByChangeLeadId())))
            throw new ForbiddenResourceAccessException("cancel change", "change");

        change.cancel(ChangeLeadId.of(command.cancelledByChangeLeadId()));
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
