package org.dxc.changeservice.change.features.commands.add_action.application;

import java.util.UUID;

/**
 * Command payload for the add action use case.
 *
 * @author SAADEN Yassin
 */
public record AddActionCommand(
        UUID changeId,
        String changeLeadId,
        String title,
        String description,
        String rollbackPlan
) {
}
