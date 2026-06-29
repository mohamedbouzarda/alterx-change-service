package org.dxc.changeservice.change.features.commands.submit_action_after_rework.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.features.commands.submit_action_after_rework.application.port.in.ISubmitActionAfterReworkHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;

/** Submits one edited Action revision and publishes targeted review notifications. */
public final class SubmitActionAfterReworkHandler implements ISubmitActionAfterReworkHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;

    public SubmitActionAfterReworkHandler(IChangeRepository changeRepository,
                                       IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void handle(SubmitActionAfterReworkCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));
        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId()))) {
            throw new ForbiddenResourceAccessException("submit action revision", "change");
        }

        change.submitActionAfterRework(command.actionId());
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
