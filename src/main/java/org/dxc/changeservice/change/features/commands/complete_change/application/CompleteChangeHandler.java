package org.dxc.changeservice.change.features.commands.complete_change.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.features.commands.complete_change.application.port.in.ICompleteChangeHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;

/**
 * Application handler for the complete change use case.
 *
 * @author SAADEN Yassin
 */
public class CompleteChangeHandler implements ICompleteChangeHandler {

    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Initializes CompleteChangeHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     */

    public CompleteChangeHandler(IChangeRepository changeRepository,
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
    public void handle(CompleteChangeCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId()))) {
            throw new ForbiddenResourceAccessException("complete change", command.changeLeadId());
        }
        // Domain guard: Change must be IN_PROGRESS, ALL Actions must be DONE.
        // If any Action is not DONE, the domain throws InvalidEntityStateTransitionException → 409.
        change.complete();

        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}