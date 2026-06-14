package org.dxc.changeservice.change.features.commands.start_change_execution.application;

import java.util.UUID;

/**
 * Command payload for the start change execution use case.
 *
 * @author SAADEN Yassin
 */
public record StartChangeExecutionCommand(UUID changeId) {
}
