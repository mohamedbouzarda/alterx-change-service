package org.dxc.changeservice.change.features.commands.submit_to_outsourcing_manager.application;

import java.util.UUID;

/**
 * Command payload for the submit to outsourcing manager use case.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @author SAADEN Yassin
 *
 */
public record SubmitToOutsourcingManagerCommand(
        UUID changeId,
        String changeLeadId
) {
}
