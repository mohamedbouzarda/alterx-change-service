package org.dxc.changeservice.change.features.commands.update_action.application;

import java.util.UUID;

/**
 * Command payload for the update action use case.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @param actionId action identifier
 * @param title title text
 * @param description description text
 * @param rollbackPlan rollback plan text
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
