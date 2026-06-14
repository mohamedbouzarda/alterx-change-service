package org.dxc.changeservice.change.features.commands.assign_team_lead.application;

import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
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
     * Creates a AssignTeamLeadHandler instance.
     *
     * @param changeRepository change repository value
     * @param eventPublisher event publisher value
     */

    public AssignTeamLeadHandler(IChangeRepository changeRepository,
                                 IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Handles the use-case request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(AssignTeamLeadCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("assign team lead", "change");

        change.assignTeamLeadToAction(command.actionId(), TeamLeadId.of(command.teamLeadId()));

        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
