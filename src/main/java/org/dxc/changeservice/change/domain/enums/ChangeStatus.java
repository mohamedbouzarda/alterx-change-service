package org.dxc.changeservice.change.domain.enums;

/**
 * Lifecycle states for the {@code Change} aggregate.
 *
 * <p>These values model the business phases coordinated by change-service and
 * its neighboring services. Legal transitions are enforced by
 * {@code Change}'s domain methods.</p>
 *
 * @author SAADEN Yassin
 */
public enum ChangeStatus {
    /** The Change Lead is creating the change and its actions. */
    DRAFT,

    /** Team Leads are reviewing assigned actions. */
    TEAM_REVIEW,

    /** The Outsourcing Manager is reviewing the full change. */
    OUTSOURCING_REVIEW,

    /** Outsourcing approval is complete and the change is waiting to be scheduled. */
    AWAITING_SCHEDULING,

    /** Scheduling is confirmed and the change is waiting for its start date. */
    READY_FOR_IMPLEMENTATION,

    /** Execution has started and Team Leads are completing actions. */
    IN_PROGRESS,

    /** All actions are done and the change is complete. */
    COMPLETED,

    /** The change was cancelled or rejected before completion. */
    CANCELLED
}
