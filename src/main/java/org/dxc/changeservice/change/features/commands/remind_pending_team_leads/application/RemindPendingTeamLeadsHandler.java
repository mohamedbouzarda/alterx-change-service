package org.dxc.changeservice.change.features.commands.remind_pending_team_leads.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.features.commands.remind_pending_team_leads.application.port.in.IRemindPendingTeamLeadsHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;


/**
 * Application handler for reminding pending Team Leads on one Change.
 *
 * @author SAADEN Yassin
 */
public class RemindPendingTeamLeadsHandler implements IRemindPendingTeamLeadsHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Initializes RemindPendingTeamLeadsHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     */

    public RemindPendingTeamLeadsHandler(IChangeRepository changeRepository, IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(RemindPendingTeamLeadsCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("remind pending team leads", "change");

        change.remindPendingTeamLeads();
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
