package org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.application;

import java.util.UUID;

/**
 * Command payload for the mark change as scheduled use case.
 *
 * @param changeId change aggregate identifier
 * @param externalScheduleId external schedule identifier
 * @author SAADEN Yassin
 *
 */
public record MarkChangeAsScheduledCommand(
        UUID changeId,
        String externalScheduleId
) {
}
