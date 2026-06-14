package org.dxc.changeservice.change.features.commands.cancel_change.application;

import java.util.UUID;

/**
 * Command payload for the cancel change use case.
 *
 * @author SAADEN Yassin
 */
public record CancelChangeCommand(UUID changeId,
                                  String cancelledByChangeLeadId) {
}
