// features/queries/filter_review_assignments/application/ReviewAssignmentFilter.java
package org.dxc.changeservice.change.features.queries.filter_review_assignments.application;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;

import java.time.Instant;
import java.util.UUID;

/**
 * isPending: true  = reviewDecision IS NULL (no decision yet).
 * false = reviewDecision IS NOT NULL (decided).
 * null  = not applied (all assignments regardless of status).
 * <p>
 * When isPending = true, the decision field is ignored by the predicate
 * builder (a pending assignment cannot have a decision).
 *
 * @author SAADEN Yassin
 */
public record ReviewAssignmentFilter(
        UUID actionId,
        UUID changeId,
        String teamLeadId,
        Boolean isPending,
        ReviewDecision decision,
        Instant assignedAfter,
        Instant assignedBefore,
        Instant reviewedAfter,
        Instant reviewedBefore
) {
    public static ReviewAssignmentFilter empty() {
        return new ReviewAssignmentFilter(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private UUID actionId;
        private UUID changeId;
        private String teamLeadId;
        private Boolean isPending;
        private ReviewDecision decision;
        private Instant assignedAfter;
        private Instant assignedBefore;
        private Instant reviewedAfter;
        private Instant reviewedBefore;

        public Builder actionId(UUID v) {
            this.actionId = v;
            return this;
        }

        public Builder changeId(UUID v) {
            this.changeId = v;
            return this;
        }

        public Builder teamLeadId(String v) {
            this.teamLeadId = v;
            return this;
        }

        public Builder isPending(Boolean v) {
            this.isPending = v;
            return this;
        }

        public Builder decision(ReviewDecision v) {
            this.decision = v;
            return this;
        }

        public Builder assignedAfter(Instant v) {
            this.assignedAfter = v;
            return this;
        }

        public Builder assignedBefore(Instant v) {
            this.assignedBefore = v;
            return this;
        }

        public Builder reviewedAfter(Instant v) {
            this.reviewedAfter = v;
            return this;
        }

        public Builder reviewedBefore(Instant v) {
            this.reviewedBefore = v;
            return this;
        }

        public ReviewAssignmentFilter build() {
            return new ReviewAssignmentFilter(
                    actionId,
                    changeId,
                    teamLeadId,
                    isPending,
                    decision,
                    assignedAfter,
                    assignedBefore,
                    reviewedAfter,
                    reviewedBefore
            );
        }
    }
}