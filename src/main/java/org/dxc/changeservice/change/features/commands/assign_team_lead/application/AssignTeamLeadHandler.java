package org.dxc.changeservice.change.features.commands.assign_team_lead.application;

import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.PreviousAssignmentId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.exceptions.TeamLeadNotEligibleException;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.in.IAssignTeamLeadHandler;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.IUserAccessContextQuery;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.UserAccessContext;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;

/**
 * Assigns an eligible Team Lead to an Action or replaces a rejected assignment.
 *
 * <p>Change Service owns the assignment rule, while User Service supplies the minimal generic access
 * context used to verify that the assignee is active and holds the {@code TEAM_LEAD} role.</p>
 */
public class AssignTeamLeadHandler implements IAssignTeamLeadHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    private final IUserAccessContextQuery userAccessContextQuery;

    public AssignTeamLeadHandler(IChangeRepository changeRepository,
                                 IEventPublisher eventPublisher,
                                 IUserAccessContextQuery userAccessContextQuery) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
        this.userAccessContextQuery = userAccessContextQuery;
    }

    /**
     * Verifies Change ownership and Team Lead eligibility before applying the aggregate transition.
     *
     * @param command assignment request
     */
    @Override
    public void handle(AssignTeamLeadCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("assign team lead", "change");

        TeamLeadId teamLeadId = TeamLeadId.of(command.teamLeadId());
        UserAccessContext accessContext = userAccessContextQuery.findAccessContextByUserId(teamLeadId.value())
                .orElseThrow(() -> new ResourceNotFoundException("User", teamLeadId.value()));
        if (!accessContext.id().equals(teamLeadId.value())
                || !accessContext.active()
                || !accessContext.roles().contains("TEAM_LEAD")) {
            throw new TeamLeadNotEligibleException(teamLeadId.value());
        }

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
