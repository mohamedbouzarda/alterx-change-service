package org.dxc.changeservice.change.features.commands.delete_change.application;

import java.util.UUID;

/**
 * Command payload for the delete change use case.
 *
 * @author SAADEN Yassin
 */
public record DeleteChangeCommand(UUID changeId,
                                  String deletedByChangeLeadId) {
}
