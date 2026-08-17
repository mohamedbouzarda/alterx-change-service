package org.dxc.changeservice.change.features.commands.create_change.application.port.out;

/**
 * Reads whether a campus currently exists in the organisation directory.
 */
public interface ICampusExistenceQuery {

    CampusLookupResult findCampus(String campusId);
}
