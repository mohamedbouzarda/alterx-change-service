package org.dxc.changeservice.change.features.commands.add_action.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;

/**
 * Inbound adapter that triggers the add action request use case.
 *
 * @param title title text
 * @param description description text
 * @param rollbackPlan rollback plan text
 * @author SAADEN Yassin
 *
 */
public record AddActionRequest(
        @NotNull(message = DomainConstraints.TITLE_NOT_NULL_MESSAGE)
        @NotBlank(message = DomainConstraints.TITLE_NOT_BLANK_MESSAGE)
        @Size(max = DomainConstraints.TITLE_MAX_LENGTH, message = DomainConstraints.TITLE_MAX_LENGTH_EXCEEDED_MESSAGE)
        @Pattern(regexp = DomainConstraints.TITLE_PATTERN, message = DomainConstraints.TITLE_PATTERN_UNMATCHED_MESSAGE)
        String title,
        @NotNull(message = DomainConstraints.DESCRIPTION_NOT_NULL_MESSAGE)
        @NotBlank(message = DomainConstraints.DESCRIPTION_NOT_BLANK_MESSAGE)
        @Size(max = DomainConstraints.DESCRIPTION_MAX_LENGTH, message = DomainConstraints.DESCRIPTION_MAX_LENGTH_EXCEEDED_MESSAGE)
        String description,
        @NotNull(message = DomainConstraints.ROLLBACK_PLAN_NOT_NULL_MESSAGE)
        @NotBlank(message = DomainConstraints.ROLLBACK_PLAN_NOT_BLANK_MESSAGE)
        @Size(max = DomainConstraints.ROLLBACK_PLAN_MAX_LENGTH, message = DomainConstraints.ROLLBACK_PLAN_MAX_LENGTH_EXCEEDED_MESSAGE)
        String rollbackPlan) {
}
