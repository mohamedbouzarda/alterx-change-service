package org.dxc.changeservice.change.features.commands.create_change.application;

import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;

/**
 * Command payload for the create change use case.
 *
 * @param changeLeadId Change Lead identifier
 * @param title title text
 * @param description description text
 * @param changeClientCampusId client campus identifier
 * @param probability risk probability input
 * @param impactLevel risk impact input
 * @author SAADEN Yassin
 *
 */
public record CreateChangeCommand(
        String changeLeadId,
        String title,
        String description,
        String changeClientCampusId,
        Probability probability,
        ImpactLevel impactLevel
) {
}
