package org.dxc.changeservice.change.features.commands.add_actions.application;

import java.util.List;
import java.util.UUID;

/**
 * Command payload for the add actions use case.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @param actionCommands action commands to apply
 * @author SAADEN Yassin
 *
 */
public record AddActionsCommand(
        UUID changeId,
        String changeLeadId,
        List<ActionCommand> actionCommands
) {
    /**
 * Command data for the action use case.
 *
 * @param title title text
 * @param description description text
 * @param rollbackPlan rollback plan text
 */
public record ActionCommand(
            String title,
            String description,
            String rollbackPlan
    ) {
    }
}
