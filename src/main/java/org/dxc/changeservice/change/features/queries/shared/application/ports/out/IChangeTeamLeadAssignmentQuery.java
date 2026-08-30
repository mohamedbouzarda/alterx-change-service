package org.dxc.changeservice.change.features.queries.shared.application.ports.out;

import java.util.UUID;

/**
 * Reads whether a Team Lead has a current review assignment in a Change.
 * This narrow access fact is shared by Change-level and nested-resource reads.
 */
public interface IChangeTeamLeadAssignmentQuery {

    boolean hasCurrentAssignment(UUID changeId, String teamLeadId);
}
