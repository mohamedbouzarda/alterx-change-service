package org.dxc.changeservice.change.features.commands.replace_team_lead.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.PreviousAssignmentId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadReplacement;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.exceptions.TeamLeadNotEligibleException;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.IUserAccessContextQuery;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.UserAccessContext;
import org.dxc.changeservice.change.features.commands.replace_team_lead.application.port.in.IReplaceTeamLeadHandler;
import org.dxc.changeservice.shared.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;

/**
 * Replaces a single rejected Team Lead assignment on an Action.
 */
public class ReplaceTeamLeadHandler implements IReplaceTeamLeadHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    private final IUserAccessContextQuery userAccessContextQuery;

    public ReplaceTeamLeadHandler(IChangeRepository changeRepository,
                                  IEventPublisher eventPublisher,
                                  IUserAccessContextQuery userAccessContextQuery) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
        this.userAccessContextQuery = userAccessContextQuery;
    }

    @Override
    public void handle(ReplaceTeamLeadCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("replace team lead", "change");

        TeamLeadId replacementId = TeamLeadId.of(command.replacementTeamLeadId());
        UserAccessContext accessContext = userAccessContextQuery.findAccessContextByUserId(replacementId.value())
                .orElseThrow(() -> new ResourceNotFoundException("User", replacementId.value()));
        if (!accessContext.id().equals(replacementId.value())
                || !accessContext.active()
                || !accessContext.roles().contains("TEAM_LEAD"))
            throw new TeamLeadNotEligibleException(replacementId.value());

        change.replaceRejectedTeamLeadsOnAction(
                command.actionId(),
                TeamLeadReplacement.of(PreviousAssignmentId.of(command.previousAssignmentId()), replacementId));

        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
