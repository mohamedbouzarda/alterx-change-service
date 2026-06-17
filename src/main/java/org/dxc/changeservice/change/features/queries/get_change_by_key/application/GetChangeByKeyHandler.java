package org.dxc.changeservice.change.features.queries.get_change_by_key.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.features.queries.common.ports.out.IUserService;
import org.dxc.changeservice.change.features.queries.get_change_by_key.application.port.in.IGetChangeByKeyHandler;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeDetailResponse;
import org.dxc.changeservice.change.features.queries.common.dtos.UserResponse;
import org.dxc.changeservice.change.features.queries.common.mappers.ChangeDomainToDto;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;

/**
 * Application handler for the get change by key use case.
 *
 * @author SAADEN Yassin
 */
public class GetChangeByKeyHandler implements IGetChangeByKeyHandler {

    private final IChangeRepository changeRepository;
    private final IUserService userService;
    /**
     * Initializes GetChangeByKeyHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param userService user service
     */

    public GetChangeByKeyHandler(IChangeRepository changeRepository,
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
    public ChangeDetailResponse handle(GetChangeByKeyQuery query) {
        // ChangeKey.of() validates format before hitting the DB — invalid key returns 422 immediately
        ChangeKey key = ChangeKey.of(query.key());

        Change change = changeRepository.findByKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("Change", query.key()));

        UserResponse user = userService
                .findUserById(change.getChangeLeadId().value())
                .orElse(null);

        return ChangeDomainToDto.toDetailResponse(change, user);
    }
}