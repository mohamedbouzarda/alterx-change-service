package org.dxc.changeservice.change.features.commands.add_actions.application;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Description;
import org.dxc.changeservice.change.domain.valueobjects.RollbackPlan;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.change.features.commands.add_actions.application.port.in.IAddActionsHandler;
import org.dxc.changeservice.change.features.commands.add_actions.application.port.out.ISequenceActionsKeysGenerator;
import org.dxc.changeservice.shared.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Application handler for the add actions use case.
 *
 */
public class AddActionsHandler implements IAddActionsHandler {
    private final IChangeRepository changeRepository;
    private final ISequenceActionsKeysGenerator keyGenerator;
    private final IEventPublisher eventPublisher;

    public AddActionsHandler(IChangeRepository changeRepository,
                             ISequenceActionsKeysGenerator keyGenerator,
                             IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.keyGenerator = keyGenerator;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     * @return handler result
     */
    @Override
    public AddActionsResult handle(AddActionsCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("add actions", "change");

        List<ActionKey> keys = keyGenerator.nextKeys(change.getKey(), command.actionCommands().size());

        List<Action> actions = new ArrayList<>(command.actionCommands().size());
        for (int i = 0; i < command.actionCommands().size(); i++) {
            var item = command.actionCommands().get(i);
            actions.add(Action.createActionStepBuilder()
                    .key(keys.get(i))
                    .title(Title.of(item.title()))
                    .description(Description.required(item.description()))
                    .rollbackPlan(RollbackPlan.required(item.rollbackPlan()))
                    .build());
        }

        Action[] actionArray = actions.toArray(Action[]::new);
        change.addActions(actionArray);
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());

        List<UUID> actionIds = Arrays.stream(actionArray).map(Action::getId).toList();
        List<String> actionKeys = Arrays.stream(actionArray).map(a -> a.getKey().value()).toList();
        return new AddActionsResult(actionIds, actionKeys);
    }
}
