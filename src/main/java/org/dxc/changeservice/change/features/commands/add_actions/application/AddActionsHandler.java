package org.dxc.changeservice.change.features.commands.add_actions.application;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Description;
import org.dxc.changeservice.change.domain.valueobjects.RollbackPlan;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.change.features.commands.add_actions.application.port.in.IAddActionsHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Application handler for the add actions use case.
 *
 * @author SAADEN Yassin
 */
public class AddActionsHandler implements IAddActionsHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;

    public AddActionsHandler(IChangeRepository changeRepository, IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public List<UUID> handle(AddActionsCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("add actions", "change");

        // Convert command items to Domain Entities
        Action[] actions = command.actionCommands().stream().map(item ->
                Action.builder()
                        .title(Title.of(item.title()))
                        .description(Description.required(item.description()))
                        .rollbackPlan(RollbackPlan.required(item.rollbackPlan()))
                        .build()
        ).toArray(Action[]::new);

        // Pass the varargs to your aggregate
        change.addActions(actions);
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());

        return Arrays.stream(actions).map(Action::getId).toList();
    }
}
