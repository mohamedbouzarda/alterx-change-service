package org.dxc.changeservice.change.features.commands.update_action.application;

import java.util.UUID;

/**
 * Command payload for the update action use case.
 *
 * @author SAADEN Yassin
 */
public record UpdateActionCommand(
        UUID changeId,
        String changeLeadId,
        UUID actionId,
        String title,        // null = no change
        String description,  // null = no change
        String rollbackPlan  // null = no change
) {
}
