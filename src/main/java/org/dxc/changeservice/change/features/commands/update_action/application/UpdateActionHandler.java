package org.dxc.changeservice.change.features.commands.update_action.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Description;
import org.dxc.changeservice.change.domain.valueobjects.RollbackPlan;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.change.features.commands.update_action.application.port.in.IUpdateActionHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;

/**
 * Application handler for the update action use case.
 *
 * @author SAADEN Yassin
 */
public class UpdateActionHandler implements IUpdateActionHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Initializes UpdateActionHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     */

    public UpdateActionHandler(IChangeRepository changeRepository, IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(UpdateActionCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("update action", "change");

        if (command.title() != null)
            change.updateActionTitle(command.actionId(), Title.of(command.title()));

        if (command.description() != null)
            change.updateActionDescription(command.actionId(),
                    Description.required(command.description()));

        if (command.rollbackPlan() != null)
            change.updateActionRollbackPlan(command.actionId(),
                    RollbackPlan.required(command.rollbackPlan()));

        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());

    }
}
