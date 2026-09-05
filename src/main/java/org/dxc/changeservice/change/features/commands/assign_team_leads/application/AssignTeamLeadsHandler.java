package org.dxc.changeservice.change.features.commands.assign_team_leads.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.exceptions.TeamLeadNotEligibleException;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.IUserAccessContextQuery;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.UserAccessContext;
import org.dxc.changeservice.change.features.commands.assign_team_leads.application.port.in.IAssignTeamLeadsHandler;
import org.dxc.changeservice.shared.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;

import java.util.ArrayList;
import java.util.List;

/**
 * Assigns multiple eligible Team Leads to an Action in bulk.
 */
public class AssignTeamLeadsHandler implements IAssignTeamLeadsHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    private final IUserAccessContextQuery userAccessContextQuery;

    public AssignTeamLeadsHandler(IChangeRepository changeRepository,
                                  IEventPublisher eventPublisher,
                                  IUserAccessContextQuery userAccessContextQuery) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
        this.userAccessContextQuery = userAccessContextQuery;
    }

    @Override
    public void handle(AssignTeamLeadsCommand command) {
        if (command.teamLeadIds() == null || command.teamLeadIds().isEmpty()) {
            throw new InvalidValueObjectException("Team lead IDs must not be null or empty.");
        }

        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId()))) {
            throw new ForbiddenResourceAccessException("assign team leads", "change");
        }

        List<TeamLeadId> teamLeadIds = new ArrayList<>();
        for (String teamLeadIdStr : command.teamLeadIds()) {
            TeamLeadId teamLeadId = TeamLeadId.of(teamLeadIdStr);
            UserAccessContext accessContext = userAccessContextQuery.findAccessContextByUserId(teamLeadId.value())
                    .orElseThrow(() -> new ResourceNotFoundException("User", teamLeadId.value()));
            if (!accessContext.id().equals(teamLeadId.value())
                    || !accessContext.active()
                    || !accessContext.roles().contains("TEAM_LEAD")) {
                throw new TeamLeadNotEligibleException(teamLeadId.value());
            }
            teamLeadIds.add(teamLeadId);
        }

        change.assignTeamLeadsToAction(command.actionId(), teamLeadIds.toArray(new TeamLeadId[0]));
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
