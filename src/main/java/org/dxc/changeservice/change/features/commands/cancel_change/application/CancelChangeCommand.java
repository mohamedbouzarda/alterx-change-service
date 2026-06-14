package org.dxc.changeservice.change.features.commands.cancel_change.application;

import java.util.UUID;

/**
 * Command payload for the cancel change use case.
 *
 * @param changeId change aggregate identifier
 * @param cancelledByChangeLeadId Change Lead identifier that cancelled the change
 * @author SAADEN Yassin
 *
 */
public record CancelChangeCommand(UUID changeId,
                                  String cancelledByChangeLeadId) {
}
