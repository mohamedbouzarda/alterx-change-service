package org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.application;

import java.util.UUID;

/**
 * Feature-layer type for the expired assignment use case.
 *
 * @param changeId change aggregate identifier
 * @param actionId action identifier
 * @param teamLeadId Team Lead identifier
 * @author SAADEN Yassin
 *
 */
public record ExpiredAssignment(
        UUID changeId,
        UUID actionId,
        String teamLeadId
) {
}
