package org.dxc.changeservice.change.features.commands.add_action.application;

import java.util.UUID;

/**
 * Command payload for the add action use case.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @param title title text
 * @param description description text
 * @param rollbackPlan rollback plan text
 * @author SAADEN Yassin
 *
 */
public record AddActionCommand(
        UUID changeId,
        String changeLeadId,
        String title,
        String description,
        String rollbackPlan
) {
}
