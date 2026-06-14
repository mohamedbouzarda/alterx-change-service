package org.dxc.changeservice.change.features.commands.create_change.application;

import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;

/**
 * Command payload for the create change use case.
 *
 * @author SAADEN Yassin
 */
public record CreateChangeCommand(
        String changeLeadId,
        String title,
        String description,
        Probability probability,
        ImpactLevel impactLevel
) {
}
