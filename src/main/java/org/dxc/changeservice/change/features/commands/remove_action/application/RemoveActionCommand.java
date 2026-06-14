package org.dxc.changeservice.change.features.commands.remove_action.application;

import java.util.UUID;

/**
 * Command payload for the remove action use case.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @param actionId action identifier
 * @author SAADEN Yassin
 *
 */
public record RemoveActionCommand(
        UUID changeId,
        String changeLeadId,
        UUID actionId
) {
}
