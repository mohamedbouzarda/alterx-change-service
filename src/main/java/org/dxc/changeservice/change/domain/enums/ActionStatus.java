package org.dxc.changeservice.change.domain.enums;

/**
 * Lifecycle states for an {@code Action} inside a {@code Change} aggregate.
 *
 * <p>The status reflects both review progress and execution progress. State
 * transitions are enforced by the aggregate/entity methods rather than by this
 * enum.</p>
 *
 * @author SAADEN Yassin
 */
public enum ActionStatus {
    /** The Change Lead is still writing or editing the action. */
    DRAFT,

    /** The action needs a Team Lead assignment after rejection or rework. */
    PENDING_ASSIGNMENT,

    /** A Team Lead has an open review assignment for this action. */
    IN_REVIEW,

    /** The assigned Team Lead approved the action for execution. */
    READY_FOR_EXECUTION,

    /** Execution has started and the Team Lead is performing the work. */
    IN_PROGRESS,

    /** Execution work is complete. */
    DONE,

    /** The parent change was cancelled or rejected. */
    CANCELLED
}
