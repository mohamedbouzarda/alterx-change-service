package org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.application;

import java.util.UUID;

/**
 * Feature-layer type for the expired assignment use case.
 *
 * @author SAADEN Yassin
 */
public record ExpiredAssignment(
        UUID changeId,
        UUID actionId,
        String teamLeadId
) {
}
