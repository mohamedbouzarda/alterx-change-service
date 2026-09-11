package org.dxc.changeservice.change.features.commands.unassign_team_lead.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.features.commands.unassign_team_lead.application.port.in.IUnassignTeamLeadHandler;
import org.dxc.changeservice.shared.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;

/**
 * Handles rollback/unassignment of pending Team Lead from an Action.
 */
public class UnassignTeamLeadHandler implements IUnassignTeamLeadHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;

    public UnassignTeamLeadHandler(IChangeRepository changeRepository,
                                   IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void handle(UnassignTeamLeadCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId()))) {
            throw new ForbiddenResourceAccessException("unassign team leads", "change");
        }

        change.unassignTeamLeadsFromAction(command.actionId(), TeamLeadId.of(command.teamLeadId()));
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
