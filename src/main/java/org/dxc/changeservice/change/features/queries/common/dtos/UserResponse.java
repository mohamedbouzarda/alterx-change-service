package org.dxc.changeservice.change.features.queries.common.dtos;

import org.dxc.changeservice.seedwork.utils.StringUtils;

/**
 * HTTP response payload for user.
 *
 * @param id resource identifier
 * @param firstName user first name
 * @param lastName user last name
 * @param email user email address
 */
public record UserResponse(String id,
                           String firstName,
                           String lastName,
                           String email) {
    /**
     * Returns the user full name.
     *
     * @return result
     */
    public String fullName() {
        if (firstName == null && lastName == null) return null;
        return (firstName != null ? StringUtils.capitalizeFirstLetter(firstName) : "") + " " + (lastName != null ? lastName.toUpperCase() : "");
    }
}
