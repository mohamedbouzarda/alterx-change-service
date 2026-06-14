// features/queries/filter_actions/application/ActionFilter.java
package org.dxc.changeservice.change.features.queries.filter_actions.application;

import org.dxc.changeservice.change.domain.enums.ActionStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * hasPendingAssignment: true = has at least one pending review.
 * false = all reviews are decided.
 * null = not applied.
 *
 * @param changeId change aggregate identifier
 * @param status lifecycle status
 * @param titleContains case-insensitive title search term
 * @param descriptionContains case-insensitive description search term
 * @param hasPendingAssignment whether a pending assignment must exist
 * @param createdAfter inclusive lower creation timestamp filter
 * @param createdBefore inclusive upper creation timestamp filter
 * @author SAADEN Yassin
 *
 */
public record ActionFilter(
        UUID changeId,
        ActionStatus status,
        String titleContains,
        String descriptionContains,
        Boolean hasPendingAssignment,
        Instant createdAfter,
        Instant createdBefore
) {
    /**
     * Creates a filter with no criteria applied.
     *
     * @return empty action filter
     */
    public static ActionFilter empty() {
        return new ActionFilter(
                null,
                null,
                null,
                null,
                null,
                null,
                null);
    }

    /**
     * Starts a builder for action filters.
     *
     * @return action filter builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for optional action filter criteria.
     */
    public static final class Builder {
        private UUID changeId;
        private ActionStatus status;
        private String titleContains;
        private String descriptionContains;
        private Boolean hasPendingAssignment;
        private Instant createdAfter;
        private Instant createdBefore;

        /**
         * Filters actions by parent change identifier.
         *
         * @param v change identifier
         * @return this builder
         */
        public Builder changeId(UUID v) {
            this.changeId = v;
            return this;
        }

        /**
         * Filters actions by lifecycle status.
         *
         * @param v action status
         * @return this builder
         */
        public Builder status(ActionStatus v) {
            this.status = v;
            return this;
        }

        /**
         * Filters actions whose title contains the provided text.
         *
         * @param v title search text
         * @return this builder
         */
        public Builder titleContains(String v) {
            this.titleContains = v;
            return this;
        }

        /**
         * Filters actions whose description contains the provided text.
         *
         * @param v description search text
         * @return this builder
         */
        public Builder descriptionContains(String v) {
            this.descriptionContains = v;
            return this;
        }

        /**
         * Filters actions by pending-assignment presence.
         *
         * @param v pending-assignment flag, or {@code null} to ignore it
         * @return this builder
         */
        public Builder hasPendingAssignment(Boolean v) {
            this.hasPendingAssignment = v;
            return this;
        }

        /**
         * Filters actions created on or after the given timestamp.
         *
         * @param v lower creation timestamp
         * @return this builder
         */
        public Builder createdAfter(Instant v) {
            this.createdAfter = v;
            return this;
        }

        /**
         * Filters actions created on or before the given timestamp.
         *
         * @param v upper creation timestamp
         * @return this builder
         */
        public Builder createdBefore(Instant v) {
            this.createdBefore = v;
            return this;
        }

        /**
         * Builds the action filter.
         *
         * @return action filter
         */
        public ActionFilter build() {
            return new ActionFilter(
                    changeId,
                    status,
                    titleContains,
                    descriptionContains,
                    hasPendingAssignment,
                    createdAfter,
                    createdBefore
            );
        }
    }
}
