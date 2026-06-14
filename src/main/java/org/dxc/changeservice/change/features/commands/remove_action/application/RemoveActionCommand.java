package org.dxc.changeservice.change.features.commands.remove_action.application;

import java.util.UUID;

/**
 * Command payload for the remove action use case.
 *
 * @author SAADEN Yassin
 */
public record RemoveActionCommand(
        UUID changeId,
        String changeLeadId,
        UUID actionId
) {
}
