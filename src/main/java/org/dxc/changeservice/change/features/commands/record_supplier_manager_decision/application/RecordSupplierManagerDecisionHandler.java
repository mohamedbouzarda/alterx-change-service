package org.dxc.changeservice.change.features.commands.record_supplier_manager_decision.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.features.commands.record_supplier_manager_decision.application.port.in.IRecordSupplierManagerDecisionHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;

/**
 * Application handler for the record supplier manager decision use case.
 *
 * @author SAADEN Yassin
 */
public class RecordSupplierManagerDecisionHandler implements IRecordSupplierManagerDecisionHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Performs the record supplier manager decision handler operation.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     *
     */

    public RecordSupplierManagerDecisionHandler(IChangeRepository changeRepository, IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(RecordSupplierManagerDecisionCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));
        change.recordSupplierManagerDecision(command.decision(), command.justification());
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
