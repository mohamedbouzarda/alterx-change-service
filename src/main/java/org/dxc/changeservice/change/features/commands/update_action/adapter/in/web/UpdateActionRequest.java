package org.dxc.changeservice.change.features.commands.update_action.adapter.in.web;

import jakarta.validation.constraints.Size;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;

/**
 * Inbound adapter that triggers the update action request use case.
 *
 * @param title title text
 * @param description description text
 * @param rollbackPlan rollback plan text
 * @author SAADEN Yassin
 *
 */
public record UpdateActionRequest(
        @Size(max = DomainConstraints.TITLE_MAX_LENGTH, message = DomainConstraints.TITLE_MAX_LENGTH_EXCEEDED_MESSAGE)
        String title,
        @Size(max = DomainConstraints.DESCRIPTION_MAX_LENGTH, message = DomainConstraints.DESCRIPTION_MAX_LENGTH_EXCEEDED_MESSAGE)
        String description,
        @Size(max = DomainConstraints.ROLLBACK_PLAN_MAX_LENGTH, message = DomainConstraints.ROLLBACK_PLAN_MAX_LENGTH_EXCEEDED_MESSAGE)
        String rollbackPlan) {
}
