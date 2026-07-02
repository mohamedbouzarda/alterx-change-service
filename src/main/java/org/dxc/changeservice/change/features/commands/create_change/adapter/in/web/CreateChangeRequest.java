package org.dxc.changeservice.change.features.commands.create_change.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;

/**
 * Inbound adapter that triggers the create change request use case.
 *
 * @param title title text
 * @param description description text
 * @param changeClientCampusId client campus identifier
 * @param probability risk probability input
 * @param impactLevel risk impact input
 * @author SAADEN Yassin
 *
 */
public record CreateChangeRequest(
        @NotNull(message = DomainConstraints.TITLE_NOT_NULL_MESSAGE)
        @NotBlank(message = DomainConstraints.TITLE_NOT_BLANK_MESSAGE)
        @Size(max = DomainConstraints.TITLE_MAX_LENGTH, message = DomainConstraints.TITLE_MAX_LENGTH_EXCEEDED_MESSAGE)
        @Pattern(regexp = DomainConstraints.TITLE_PATTERN, message = DomainConstraints.TITLE_PATTERN_UNMATCHED_MESSAGE)
        String title,

        @NotBlank(message = DomainConstraints.DESCRIPTION_NOT_BLANK_MESSAGE)
        @NotNull(message = DomainConstraints.DESCRIPTION_NOT_NULL_MESSAGE)
        @Size(max = DomainConstraints.DESCRIPTION_MAX_LENGTH, message = DomainConstraints.DESCRIPTION_MAX_LENGTH_EXCEEDED_MESSAGE)
        String description,

        @NotNull(message = DomainConstraints.CHANGE_CLIENT_CAMPUS_ID_NOT_NULL_MESSAGE)
        @NotBlank(message = DomainConstraints.CHANGE_CLIENT_CAMPUS_ID_NOT_BLANK_MESSAGE)
        @Size(max = DomainConstraints.CHANGE_CLIENT_CAMPUS_ID_MAX_LENGTH,
                message = DomainConstraints.CHANGE_CLIENT_CAMPUS_ID_MAX_LENGTH_EXCEEDED_MESSAGE)
        String changeClientCampusId,

        @NotNull(message = DomainConstraints.PROBABILITY_NOT_NULL_MESSAGE)
        Probability probability,

        @NotNull(message = DomainConstraints.IMPACT_LEVEL_NOT_NULL_MESSAGE)
        ImpactLevel impactLevel
) {
}
