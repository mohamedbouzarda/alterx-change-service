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
 * @param actionId action identifier
 * @param changeId change aggregate identifier
 * @param teamLeadId Team Lead identifier
 * @param isPending whether the assignment is still pending
 * @param decision recorded review decision
 * @param assignedAfter inclusive lower assignment timestamp filter
 * @param assignedBefore inclusive upper assignment timestamp filter
 * @param reviewedAfter inclusive lower review timestamp filter
 * @param reviewedBefore inclusive upper review timestamp filter
 * @author SAADEN Yassin
 *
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
    /**
     * Creates a filter with no criteria applied.
     *
     * @return empty review-assignment filter
     */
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

    /**
     * Starts a builder for review-assignment filters.
     *
     * @return review-assignment filter builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for optional review-assignment filter criteria.
     */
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

        /**
         * Filters assignments by action identifier.
         *
         * @param v action identifier
         * @return this builder
         */
        public Builder actionId(UUID v) {
            this.actionId = v;
            return this;
        }

        /**
         * Filters assignments by change identifier.
         *
         * @param v change identifier
         * @return this builder
         */
        public Builder changeId(UUID v) {
            this.changeId = v;
            return this;
        }

        /**
         * Filters assignments by Team Lead identifier.
         *
         * @param v Team Lead identifier
         * @return this builder
         */
        public Builder teamLeadId(String v) {
            this.teamLeadId = v;
            return this;
        }

        /**
         * Filters assignments by pending status.
         *
         * @param v pending flag, or {@code null} to ignore it
         * @return this builder
         */
        public Builder isPending(Boolean v) {
            this.isPending = v;
            return this;
        }

        /**
         * Filters assignments by recorded decision.
         *
         * @param v review decision
         * @return this builder
         */
        public Builder decision(ReviewDecision v) {
            this.decision = v;
            return this;
        }

        /**
         * Filters assignments created on or after the given timestamp.
         *
         * @param v lower assignment timestamp
         * @return this builder
         */
        public Builder assignedAfter(Instant v) {
            this.assignedAfter = v;
            return this;
        }

        /**
         * Filters assignments created on or before the given timestamp.
         *
         * @param v upper assignment timestamp
         * @return this builder
         */
        public Builder assignedBefore(Instant v) {
            this.assignedBefore = v;
            return this;
        }

        /**
         * Filters assignments reviewed on or after the given timestamp.
         *
         * @param v lower review timestamp
         * @return this builder
         */
        public Builder reviewedAfter(Instant v) {
            this.reviewedAfter = v;
            return this;
        }

        /**
         * Filters assignments reviewed on or before the given timestamp.
         *
         * @param v upper review timestamp
         * @return this builder
         */
        public Builder reviewedBefore(Instant v) {
            this.reviewedBefore = v;
            return this;
        }

        /**
         * Builds the review-assignment filter.
         *
         * @return review-assignment filter
         */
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
