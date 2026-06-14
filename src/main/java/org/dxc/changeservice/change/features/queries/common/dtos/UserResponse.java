package org.dxc.changeservice.change.features.queries.common.dtos;

import org.dxc.changeservice.seedwork.utils.StringUtils;

public record UserResponse(String id,
                           String firstName,
                           String lastName,
                           String email) {
    public String fullName() {
        if (firstName == null && lastName == null) return null;
        return (firstName != null ? StringUtils.capitalizeFirstLetter(firstName) : "") + " " + (lastName != null ? lastName.toUpperCase() : "");
    }
}
