package org.dxc.changeservice.change.features.commands.create_change.application;

import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;

/**
 * Command payload for the create change use case.
 *
 * @param changeLeadId Change Lead identifier
 * @param ownerCampusId immutable campus snapshot taken from the authenticated Change Lead token
 * @param title title text
 * @param description description text
 * @param clientCampusId client campus identifier
 * @param probability risk probability input
 * @param impactLevel risk impact input
 *
 */
public record CreateChangeCommand(
        String changeLeadId,
        String ownerCampusId,
        String title,
        String description,
        String clientCampusId,
        Probability probability,
        ImpactLevel impactLevel
) {
}
