package org.dxc.changeservice.change.features.commands.update_change.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeClientCampusId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Description;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.change.features.commands.update_change.application.port.in.IUpdateChangeHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;

/**
 * Application handler for the update change use case.
 *
 * @author SAADEN Yassin
 */
public class UpdateChangeHandler implements IUpdateChangeHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    /**
     * Initializes UpdateChangeHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     */

    public UpdateChangeHandler(IChangeRepository changeRepository, IEventPublisher eventPublisher) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(UpdateChangeCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("update change", "change");

        if (command.title() != null)
            change.updateTitle(Title.of(command.title()));

        if (command.description() != null)
            change.updateDescription(Description.required(command.description()));

        if (command.changeClientCampusId() != null)
            change.updateChangeClientCampusId(
                    ChangeClientCampusId.of(command.changeClientCampusId()));

        if (command.probability() != null || command.impactLevel() != null)
            change.updateRisk(
                    command.probability() != null ? command.probability() : change.getProbability(),
                    command.impactLevel() != null ? command.impactLevel() : change.getImpactLevel());

        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
