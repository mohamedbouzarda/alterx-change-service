package org.dxc.changeservice.change.features.commands.update_change.application;

import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;

import java.util.UUID;

/**
 * Command payload for the update change use case.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @param title title text
 * @param description description text
 * @param changeClientCampusId client campus identifier
 * @param probability risk probability input
 * @param impactLevel risk impact input
 * @author SAADEN Yassin
 *
 */
public record UpdateChangeCommand(
        UUID changeId,
        String changeLeadId,
        String title,
        String description,
        String changeClientCampusId,
        Probability probability,
        ImpactLevel impactLevel) {
}
