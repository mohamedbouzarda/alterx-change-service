package org.dxc.changeservice.change.features.commands.notify_assigned_team_leads.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.features.commands.notify_assigned_team_leads.application.port.in.INotifyAssignedTeamLeadsHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;


/**
 * Application handler for the notify assigned team leads use case.
 *
 * @author SAADEN Yassin
 */
public class NotifyAssignedTeamLeadsHandler implements INotifyAssignedTeamLeadsHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Initializes NotifyAssignedTeamLeadsHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     */

    public NotifyAssignedTeamLeadsHandler(IChangeRepository changeRepository, IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(NotifyAssignedTeamLeadsCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("notify assigned team leads", "change");

        change.notifyAssignedTeamLeads();
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
