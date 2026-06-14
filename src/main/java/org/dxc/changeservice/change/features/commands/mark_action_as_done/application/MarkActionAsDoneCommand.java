package org.dxc.changeservice.change.features.commands.mark_action_as_done.application;

import java.util.UUID;

/**
 * Command payload for the mark action as done use case.
 *
 * @param changeId change aggregate identifier
 * @param teamLeadId Team Lead identifier
 * @param actionId action identifier
 * @author SAADEN Yassin
 *
 */
public record MarkActionAsDoneCommand(
        UUID changeId,
        String teamLeadId,
        UUID actionId
) {
}