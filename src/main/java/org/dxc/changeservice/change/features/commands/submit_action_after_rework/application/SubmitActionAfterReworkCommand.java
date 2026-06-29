package org.dxc.changeservice.change.features.commands.submit_action_after_rework.application;

import java.util.UUID;

/** Command that submits edited Action content after a Team Lead requested rework. */
public record SubmitActionAfterReworkCommand(
        UUID changeId,
        String changeLeadId,
        UUID actionId
) {
}
