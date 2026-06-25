package org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.application.port.in.IRecordOutsourcingManagerDecisionHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;

/**
 * Application handler for the record outsourcing manager decision use case.
 *
 * @author SAADEN Yassin
 */
public class RecordOutsourcingManagerDecisionHandler implements IRecordOutsourcingManagerDecisionHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Performs the record outsourcing manager decision handler operation.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     *
     */

    public RecordOutsourcingManagerDecisionHandler(IChangeRepository changeRepository, IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(RecordOutsourcingManagerDecisionCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));
        change.recordOutsourcingManagerDecision(command.decision(), command.justification());
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
