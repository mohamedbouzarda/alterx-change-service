// features/queries/filter_changes/application/ChangeFilter.java
package org.dxc.changeservice.change.features.queries.filter_changes.application;

import org.dxc.changeservice.change.domain.enums.*;

import java.time.Instant;

/**
 * All fields are nullable. null = "not applied" — the predicate builder skips null fields.
 * Use the inner Builder for ergonomic construction in tests and controllers.
 * <p>
 * This record is pure Java — zero QueryDSL, zero Spring. The infrastructure
 * layer is responsible for translating this into a database predicate.
 *
 * @author SAADEN Yassin
 */
public record ChangeFilter(
        ChangeStatus status,
        RiskLevel riskLevel,
        Integer riskScoreMin,
        Integer riskScoreMax,
        Probability probability,
        ImpactLevel impactLevel,
        String changeLeadId,
        String titleContains,
        String descriptionContains,
        Instant submittedAfter,
        Instant submittedBefore,
        Instant createdAfter,
        Instant createdBefore
) {
    public static ChangeFilter empty() {
        return new ChangeFilter(
                null,
                null,
                null,
                null,
                null,
                null,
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
        private ChangeStatus status;
        private RiskLevel riskLevel;
        private Integer riskScoreMin;
        private Integer riskScoreMax;
        private Probability probability;
        private ImpactLevel impactLevel;
        private String changeLeadId;
        private String titleContains;
        private String descriptionContains;
        private Instant submittedAfter;
        private Instant submittedBefore;
        private Instant createdAfter;
        private Instant createdBefore;

        public Builder status(ChangeStatus value) {
            this.status = value;
            return this;
        }

        public Builder riskLevel(RiskLevel value) {
            this.riskLevel = value;
            return this;
        }

        public Builder riskScoreMin(Integer value) {
            this.riskScoreMin = value;
            return this;
        }

        public Builder riskScoreMax(Integer value) {
            this.riskScoreMax = value;
            return this;
        }

        public Builder probability(Probability value) {
            this.probability = value;
            return this;
        }

        public Builder impactLevel(ImpactLevel value) {
            this.impactLevel = value;
            return this;
        }

        public Builder changeLeadId(String value) {
            this.changeLeadId = value;
            return this;
        }

        public Builder titleContains(String value) {
            this.titleContains = value;
            return this;
        }

        public Builder descriptionContains(String value) {
            this.descriptionContains = value;
            return this;
        }

        public Builder submittedAfter(Instant value) {
            this.submittedAfter = value;
            return this;
        }

        public Builder submittedBefore(Instant value) {
            this.submittedBefore = value;
            return this;
        }

        public Builder createdAfter(Instant value) {
            this.createdAfter = value;
            return this;
        }

        public Builder createdBefore(Instant value) {
            this.createdBefore = value;
            return this;
        }

        public ChangeFilter build() {
            return new ChangeFilter(
                    status,
                    riskLevel,
                    riskScoreMin,
                    riskScoreMax,
                    probability,
                    impactLevel,
                    changeLeadId,
                    titleContains,
                    descriptionContains,
                    submittedAfter,
                    submittedBefore,
                    createdAfter,
                    createdBefore
            );
        }
    }
}