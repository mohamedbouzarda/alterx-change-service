package org.dxc.changeservice.change.features.commands.delete_change.application;

import java.util.UUID;

/**
 * Command payload for the delete change use case.
 *
 * @param changeId change aggregate identifier
 * @param deletedByChangeLeadId Change Lead identifier that deleted the change
 * @author SAADEN Yassin
 *
 */
public record DeleteChangeCommand(UUID changeId,
                                  String deletedByChangeLeadId) {
}
