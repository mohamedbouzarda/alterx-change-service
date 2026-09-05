package org.dxc.changeservice.change.features.commands.unassign_team_leads.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.features.commands.unassign_team_leads.application.port.in.IUnassignTeamLeadsHandler;
import org.dxc.changeservice.shared.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;

/**
 * Handles rollback/unassignment of pending Team Leads from an Action.
 */
public class UnassignTeamLeadsHandler implements IUnassignTeamLeadsHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;

    public UnassignTeamLeadsHandler(IChangeRepository changeRepository,
                                    IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void handle(UnassignTeamLeadsCommand command) {
        if (command.teamLeadIds() == null || command.teamLeadIds().isEmpty()) {
            throw new InvalidValueObjectException("Team lead IDs must not be null or empty.");
        }

        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId()))) {
            throw new ForbiddenResourceAccessException("unassign team leads", "change");
        }

        TeamLeadId[] teamLeadIds = command.teamLeadIds().stream()
                .map(TeamLeadId::of)
                .toArray(TeamLeadId[]::new);

        change.unassignTeamLeadsFromAction(command.actionId(), teamLeadIds);
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
