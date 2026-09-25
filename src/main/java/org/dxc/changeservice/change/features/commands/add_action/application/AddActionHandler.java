package org.dxc.changeservice.change.features.commands.add_action.application;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Description;
import org.dxc.changeservice.change.domain.valueobjects.RollbackPlan;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.change.features.commands.add_action.application.port.in.IAddActionHandler;
import org.dxc.changeservice.change.features.commands.add_action.application.port.out.ISequenceActionKeyGenerator;
import org.dxc.changeservice.shared.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;

/**
 * Application handler for the add action use case.
 *
 */
public class AddActionHandler implements IAddActionHandler {
    private final IChangeRepository changeRepository;
    private final ISequenceActionKeyGenerator keyGenerator;
    private final IEventPublisher eventPublisher;

    public AddActionHandler(IChangeRepository changeRepository,
                            ISequenceActionKeyGenerator keyGenerator,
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
    public AddActionResult handle(AddActionCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("add action", "change");

        ActionKey key = keyGenerator.nextKey(change.getKey());

        Action action = Action.createActionStepBuilder()
                .key(key)
                .title(Title.of(command.title()))
                .description(Description.required(command.description()))
                .rollbackPlan(RollbackPlan.required(command.rollbackPlan()))
                .build();

        change.addActions(action);
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
        return new AddActionResult(action.getId(), key.value());
    }
}
