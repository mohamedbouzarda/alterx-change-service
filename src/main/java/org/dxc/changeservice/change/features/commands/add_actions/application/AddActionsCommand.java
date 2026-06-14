package org.dxc.changeservice.change.features.commands.add_actions.application;

import java.util.List;
import java.util.UUID;

/**
 * Command payload for the add actions use case.
 *
 * @author SAADEN Yassin
 */
public record AddActionsCommand(
        UUID changeId,
        String changeLeadId,
        List<ActionCommand> actionCommands
) {
    public record ActionCommand(
            String title,
            String description,
            String rollbackPlan
    ) {
    }
}
