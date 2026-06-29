package org.dxc.changeservice.change.features.commands.assign_team_lead.application;

import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.PreviousAssignmentId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.in.IAssignTeamLeadHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;

/**
 * Application handler for the assign team lead use case.
 *
 * @author SAADEN Yassin
 */
public class AssignTeamLeadHandler implements IAssignTeamLeadHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Initializes AssignTeamLeadHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     */

    public AssignTeamLeadHandler(IChangeRepository changeRepository,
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
    public void handle(AssignTeamLeadCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("assign team lead", "change");

        TeamLeadId teamLeadId = TeamLeadId.of(command.teamLeadId());
        if (command.previousAssignmentId() == null) {
            change.assignTeamLeadToAction(command.actionId(), teamLeadId);
        } else {
            change.replaceRejectedTeamLeadOnAction(
                    command.actionId(),
                    PreviousAssignmentId.of(command.previousAssignmentId()),
                    teamLeadId);
        }

        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
