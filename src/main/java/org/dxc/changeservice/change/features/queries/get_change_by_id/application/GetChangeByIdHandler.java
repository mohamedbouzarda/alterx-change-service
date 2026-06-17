package org.dxc.changeservice.change.features.queries.get_change_by_id.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.features.queries.get_change_by_id.application.port.in.IGetChangeByIdHandler;
import org.dxc.changeservice.change.features.queries.common.ports.out.IUserService;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeDetailResponse;
import org.dxc.changeservice.change.features.queries.common.dtos.UserResponse;
import org.dxc.changeservice.change.features.queries.common.mappers.ChangeDomainToDto;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;

/**
 * Application handler for the get change by id use case.
 *
 * @author SAADEN Yassin
 */
public class GetChangeByIdHandler implements IGetChangeByIdHandler {

    private final IChangeRepository changeRepository;
    private final IUserService userService;
    /**
     * Initializes GetChangeByIdHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param userService user service
     */

    public GetChangeByIdHandler(IChangeRepository changeRepository,
                                IUserService userService) {
        this.changeRepository = changeRepository;
        this.userService = userService;
    }
    /**
     * Executes the application request.
     *
     * @param query query
     * @return handler result
     */

    @Override
    public ChangeDetailResponse handle(GetChangeByIdQuery query) {
        Change change = changeRepository.findById(query.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", query.changeId()));

        // One Feign call per request — acceptable for a detail endpoint.
        // If User Service is down, fallback returns Optional.empty() → user is null → names are null.
        UserResponse user = userService
                .findUserById(change.getChangeLeadId().value())
                .orElse(null);

        return ChangeDomainToDto.toDetailResponse(change, user);
    }
}