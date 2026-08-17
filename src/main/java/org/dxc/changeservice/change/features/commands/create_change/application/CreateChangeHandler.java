package org.dxc.changeservice.change.features.commands.create_change.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Description;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.change.features.commands.create_change.application.port.in.ICreateChangeHandler;
import org.dxc.changeservice.change.features.commands.create_change.application.port.out.CampusLookupResult;
import org.dxc.changeservice.change.features.commands.create_change.application.port.out.ICampusExistenceQuery;
import org.dxc.changeservice.change.features.commands.create_change.application.port.out.ISequenceChangeKeyGenerator;
import org.dxc.changeservice.seedwork.application.exceptions.DependencyUnavailableException;
import org.dxc.changeservice.seedwork.application.exceptions.DuplicateResourceException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;

import java.util.UUID;

/**
 * Application handler for the create change use case.
 *
 */
public class CreateChangeHandler implements ICreateChangeHandler {

    private final IChangeRepository changeRepository;
    private final ICampusExistenceQuery campusExistenceQuery;
    private final ISequenceChangeKeyGenerator keyGenerator;
    private final IEventPublisher eventPublisher;

    public CreateChangeHandler(IChangeRepository changeRepository,
                               ICampusExistenceQuery campusExistenceQuery,
                               ISequenceChangeKeyGenerator keyGenerator,
                               IEventPublisher eventPublisher){
        this.changeRepository = changeRepository;
        this.campusExistenceQuery = campusExistenceQuery;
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
    public UUID handle(CreateChangeCommand command) {
        validateClientCampus(command.clientCampusId());
        // Generate the key ONCE — each call increments the DB sequence
        ChangeKey key = keyGenerator.nextKey();

        if (changeRepository.existsByKey(key)) {
            throw new DuplicateResourceException("Change", key);
        }

        Change change = Change.createChangeStepBuilder()
                .key(key)
                .title(Title.of(command.title()))
                .description(Description.required(command.description()))
                .probability(command.probability())
                .impactLevel(command.impactLevel())
                .clientCampusId(CampusId.of(command.clientCampusId()))
                .ownerCampusId(CampusId.of(command.ownerCampusId()))
                .changeLeadId(ChangeLeadId.of(command.changeLeadId()))
                .build();

        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
        return change.getId();
    }

    private void validateClientCampus(String campusId) {
        CampusLookupResult result = campusExistenceQuery.findCampus(campusId);
        if (result == CampusLookupResult.NOT_FOUND) {
            throw new ResourceNotFoundException("Campus", campusId);
        }
        if (result == CampusLookupResult.UNAVAILABLE) {
            throw new DependencyUnavailableException("Org Service");
        }
    }
}
