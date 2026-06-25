package org.dxc.changeservice.change.features.commands.submit_to_outsourcing_manager.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;
import org.dxc.changeservice.change.features.commands.submit_to_outsourcing_manager.application.port.in.ISubmitToOutsourcingManagerHandler;


/**
 * Application handler for the submit to outsourcing manager use case.
 *
 * @author SAADEN Yassin
 */
public class SubmitToOutsourcingManagerHandler implements ISubmitToOutsourcingManagerHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Initializes SubmitToOutsourcingManagerHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     */

    public SubmitToOutsourcingManagerHandler(IChangeRepository changeRepository, IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(SubmitToOutsourcingManagerCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("submit change to outsourcing manager", "change");

        change.submitToOutsourcingManager();
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
