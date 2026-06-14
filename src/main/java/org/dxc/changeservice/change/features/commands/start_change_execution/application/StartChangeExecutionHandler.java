package org.dxc.changeservice.change.features.commands.start_change_execution.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.features.commands.start_change_execution.application.port.in.IStartChangeExecution;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;

/**
 * Application handler for the start change execution use case.
 *
 * @author SAADEN Yassin
 */
public class StartChangeExecutionHandler implements IStartChangeExecution {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Creates a StartChangeExecutionHandler instance.
     *
     * @param changeRepository change repository value
     * @param eventPublisher event publisher value
     */

    public StartChangeExecutionHandler(IChangeRepository changeRepository, IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Handles the use-case request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(StartChangeExecutionCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        change.startExecution();
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
