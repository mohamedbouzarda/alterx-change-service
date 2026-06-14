package org.dxc.changeservice.change.features.commands.record_team_lead_decision.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.features.commands.record_team_lead_decision.application.port.in.IRecordTeamLeadDecisionHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;

/**
 * Application handler for the record team lead decision use case.
 *
 * @author SAADEN Yassin
 */
public class RecordTeamLeadDecisionHandler implements IRecordTeamLeadDecisionHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Returns the record team lead decision handler operation.
     *
     * @param changeRepository change repository value
     * @param eventPublisher event publisher value
     *
     */

    public RecordTeamLeadDecisionHandler(IChangeRepository changeRepository, IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Handles the use-case request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(RecordTeamLeadDecisionCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        change.recordTeamLeadDecisionOnAction(
                command.actionId(),
                TeamLeadId.of(command.teamLeadId()),
                command.decision(),
                command.justification()
        );
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
