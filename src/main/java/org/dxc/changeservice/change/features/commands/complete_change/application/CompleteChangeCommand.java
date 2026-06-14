package org.dxc.changeservice.change.features.commands.complete_change.application;

import java.util.UUID;

/**
 * Command payload for the complete change use case.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @author SAADEN Yassin
 *
 */
public record CompleteChangeCommand(UUID changeId, String changeLeadId) {
}