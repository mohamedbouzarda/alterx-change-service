package org.dxc.changeservice.change.features.commands.add_action.application;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Description;
import org.dxc.changeservice.change.domain.valueobjects.RollbackPlan;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.change.features.commands.add_action.application.port.in.IAddActionHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;

import java.util.UUID;

/**
 * Application handler for the add action use case.
 *
 * @author SAADEN Yassin
 */
public class AddActionHandler implements IAddActionHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Creates a AddActionHandler instance.
     *
     * @param changeRepository change repository value
     * @param eventPublisher event publisher value
     */

    public AddActionHandler(IChangeRepository changeRepository, IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Handles the use-case request.
     *
     * @param command command to handle
     * @return handler result
     */

    @Override
    public UUID handle(AddActionCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId())); // 1

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId()))) //2
            throw new ForbiddenResourceAccessException("add action", "change");

        Action action = Action.createActionStepBuilder()
                .title(Title.of(command.title()))
                .description(Description.required(command.description()))
                .rollbackPlan(RollbackPlan.required(command.rollbackPlan()))
                .build(); // 3

        change.addActions(action); // 4
        changeRepository.save(change); // 5
        eventPublisher.publishAll(change.pullDomainEvents()); // 6
        return action.getId();
    }
}
