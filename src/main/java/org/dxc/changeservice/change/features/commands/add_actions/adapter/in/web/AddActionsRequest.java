package org.dxc.changeservice.change.features.commands.add_actions.adapter.in.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;

import java.util.List;

/**
 * Inbound adapter that triggers the add actions request use case.
 *
 * @param actions action items
 * @author SAADEN Yassin
 *
 */
public record AddActionsRequest(
    /**
 * HTTP request payload for action.
 *
 * @param title title text
 * @param description description text
 * @param rollbackPlan rollback plan text
 */
        @NotEmpty(message = "You must provide at least one action")
        List<@Valid ActionRequest> actions
) {
/**
 * Returns the action request operation.
 *
 * @param title title value
 * @param description description value
 * @param rollbackPlan rollback plan value
 *
 */
public record ActionRequest(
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
}
