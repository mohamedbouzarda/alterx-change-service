package org.dxc.changeservice.change.features.queries.common.ports.out;

import org.dxc.changeservice.change.features.queries.common.dtos.UserResponse;

import java.util.Optional;

/**
 * Contract for user service.
 */
public interface IUserService {
    Optional<UserResponse> findUserById(String userId);
}
