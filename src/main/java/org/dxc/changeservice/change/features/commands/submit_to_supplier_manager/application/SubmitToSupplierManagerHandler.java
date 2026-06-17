package org.dxc.changeservice.change.features.commands.submit_to_supplier_manager.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;
import org.dxc.changeservice.change.features.commands.submit_to_supplier_manager.application.port.in.ISubmitToSupplierManagerHandler;


/**
 * Application handler for the submit to supplier manager use case.
 *
 * @author SAADEN Yassin
 */
public class SubmitToSupplierManagerHandler implements ISubmitToSupplierManagerHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Initializes SubmitToSupplierManagerHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     */

    public SubmitToSupplierManagerHandler(IChangeRepository changeRepository, IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(SubmitToSupplierManagerCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("submit change to supplier manager", "change");

        change.submitToSupplierManager();
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
