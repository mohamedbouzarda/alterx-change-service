package org.dxc.changeservice.change.features.commands.create_change.application.port.out;

/**
 * Outcome of validating a client campus with Org Service.
 */
public enum CampusLookupResult {
    EXISTS,
    NOT_FOUND,
    UNAVAILABLE
}
