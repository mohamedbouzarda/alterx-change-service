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
 * @author SAADEN Yassin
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

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private UUID changeId;
        private ActionStatus status;
        private String titleContains;
        private String descriptionContains;
        private Boolean hasPendingAssignment;
        private Instant createdAfter;
        private Instant createdBefore;

        public Builder changeId(UUID v) {
            this.changeId = v;
            return this;
        }

        public Builder status(ActionStatus v) {
            this.status = v;
            return this;
        }

        public Builder titleContains(String v) {
            this.titleContains = v;
            return this;
        }

        public Builder descriptionContains(String v) {
            this.descriptionContains = v;
            return this;
        }

        public Builder hasPendingAssignment(Boolean v) {
            this.hasPendingAssignment = v;
            return this;
        }

        public Builder createdAfter(Instant v) {
            this.createdAfter = v;
            return this;
        }

        public Builder createdBefore(Instant v) {
            this.createdBefore = v;
            return this;
        }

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