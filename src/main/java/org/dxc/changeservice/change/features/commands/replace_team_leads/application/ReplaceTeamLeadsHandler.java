package org.dxc.changeservice.change.features.commands.replace_team_leads.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.PreviousAssignmentId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadReplacement;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.exceptions.TeamLeadNotEligibleException;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.IUserAccessContextQuery;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.UserAccessContext;
import org.dxc.changeservice.change.features.commands.replace_team_leads.application.port.in.IReplaceTeamLeadsHandler;
import org.dxc.changeservice.shared.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;

import java.util.List;

/**
 * Replaces multiple rejected Team Lead assignments on an Action in bulk.
 */
public class ReplaceTeamLeadsHandler implements IReplaceTeamLeadsHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    private final IUserAccessContextQuery userAccessContextQuery;

    public ReplaceTeamLeadsHandler(IChangeRepository changeRepository,
                                   IEventPublisher eventPublisher,
                                   IUserAccessContextQuery userAccessContextQuery) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
        this.userAccessContextQuery = userAccessContextQuery;
    }

    @Override
    public void handle(ReplaceTeamLeadsCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("replace team leads", "change");

        List<TeamLeadReplacement> replacements = command.replacements().stream()
                .map(item -> {
                    TeamLeadId replacementId = TeamLeadId.of(item.replacementTeamLeadId());
                    UserAccessContext accessContext = userAccessContextQuery.findAccessContextByUserId(replacementId.value())
                            .orElseThrow(() -> new ResourceNotFoundException("User", replacementId.value()));
                    if (!accessContext.id().equals(replacementId.value())
                            || !accessContext.active()
                            || !accessContext.roles().contains("TEAM_LEAD"))
                        throw new TeamLeadNotEligibleException(replacementId.value());
                    return TeamLeadReplacement.of(PreviousAssignmentId.of(item.previousAssignmentId()), replacementId);
                })
                .toList();

        change.replaceRejectedTeamLeadsOnAction(
                command.actionId(),
                replacements.toArray(new TeamLeadReplacement[0]));

        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
