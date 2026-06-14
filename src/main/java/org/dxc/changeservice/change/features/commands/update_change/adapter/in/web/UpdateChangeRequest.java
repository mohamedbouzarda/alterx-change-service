package org.dxc.changeservice.change.features.commands.update_change.adapter.in.web;

import jakarta.validation.constraints.Size;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;

/**
 * Inbound adapter that triggers the update change request use case.
 *
 * @param title title text
 * @param description description text
 * @param probability risk probability input
 * @param impactLevel risk impact input
 * @author SAADEN Yassin
 *
 */
public record UpdateChangeRequest(
        @Size(max = DomainConstraints.TITLE_MAX_LENGTH, message = DomainConstraints.TITLE_MAX_LENGTH_EXCEEDED_MESSAGE)
        String title,
        @Size(max = DomainConstraints.DESCRIPTION_MAX_LENGTH, message = DomainConstraints.DESCRIPTION_MAX_LENGTH_EXCEEDED_MESSAGE)
        String description,
        Probability probability,
        ImpactLevel impactLevel) {
}
