package org.dxc.changeservice.change.features.commands.update_change.application;

import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;

import java.util.UUID;

/**
 * Command payload for the update change use case.
 *
 * @author SAADEN Yassin
 */
public record UpdateChangeCommand(
        UUID changeId,
        String changeLeadId,
        String title,
        String description,
        Probability probability,
        ImpactLevel impactLevel) {
}
