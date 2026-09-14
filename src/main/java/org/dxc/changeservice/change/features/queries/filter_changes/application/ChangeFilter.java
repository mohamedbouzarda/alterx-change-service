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
 * @param status lifecycle status
 * @param riskLevel derived risk level
 * @param riskScoreMin minimum risk score filter
 * @param riskScoreMax maximum risk score filter
 * @param probability risk probability input
 * @param impactLevel risk impact input
 * @param changeLeadId Change Lead identifier
 * @param clientCampusId client campus identifier
 * @param ownerCampusId owner campus identifier
 * @param keyContains case-insensitive change business key search term
 * @param titleContains case-insensitive title search term
 * @param descriptionContains case-insensitive description search term
 * @param createdAfter inclusive lower creation timestamp filter
 * @param createdBefore inclusive upper creation timestamp filter
 *
 */
public record ChangeFilter(
        ChangeStatus status,
        RiskLevel riskLevel,
        Integer riskScoreMin,
        Integer riskScoreMax,
        Probability probability,
        ImpactLevel impactLevel,
        String changeLeadId,
        String clientCampusId,
        String ownerCampusId,
        String keyContains,
        String titleContains,
        String descriptionContains,
        Instant createdAfter,
        Instant createdBefore
) {
    /**
     * Creates a filter with no criteria applied.
     *
     * @return empty change filter
     */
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
                null,
                null);
    }

    /**
     * Starts a builder for change filters.
     *
     * @return change filter builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for optional change filter criteria.
     */
    public static final class Builder {
        private ChangeStatus status;
        private RiskLevel riskLevel;
        private Integer riskScoreMin;
        private Integer riskScoreMax;
        private Probability probability;
        private ImpactLevel impactLevel;
        private String changeLeadId;
        private String clientCampusId;
        private String ownerCampusId;
        private String keyContains;
        private String titleContains;
        private String descriptionContains;
        private Instant createdAfter;
        private Instant createdBefore;

        /**
         * Filters changes by lifecycle status.
         *
         * @param value change status
         * @return this builder
         */
        public Builder status(ChangeStatus value) {
            this.status = value;
            return this;
        }

        /**
         * Filters changes by derived risk level.
         *
         * @param value risk level
         * @return this builder
         */
        public Builder riskLevel(RiskLevel value) {
            this.riskLevel = value;
            return this;
        }

        /**
         * Filters changes with a risk score greater than or equal to the value.
         *
         * @param value minimum risk score
         * @return this builder
         */
        public Builder riskScoreMin(Integer value) {
            this.riskScoreMin = value;
            return this;
        }

        /**
         * Filters changes with a risk score less than or equal to the value.
         *
         * @param value maximum risk score
         * @return this builder
         */
        public Builder riskScoreMax(Integer value) {
            this.riskScoreMax = value;
            return this;
        }

        /**
         * Filters changes by risk probability.
         *
         * @param value probability
         * @return this builder
         */
        public Builder probability(Probability value) {
            this.probability = value;
            return this;
        }

        /**
         * Filters changes by risk impact level.
         *
         * @param value impact level
         * @return this builder
         */
        public Builder impactLevel(ImpactLevel value) {
            this.impactLevel = value;
            return this;
        }

        /**
         * Filters changes by owning Change Lead.
         *
         * @param value Change Lead identifier
         * @return this builder
         */
        public Builder changeLeadId(String value) {
            this.changeLeadId = value;
            return this;
        }

        public Builder clientCampusId(String value) {
            this.clientCampusId = value;
            return this;
        }

        public Builder ownerCampusId(String value) {
            this.ownerCampusId = value;
            return this;
        }

        /**
         * Filters changes whose business key contains the provided text.
         *
         * @param value change key search text
         * @return this builder
         */
        public Builder keyContains(String value) {
            this.keyContains = value;
            return this;
        }

        /**
         * Filters changes whose title contains the provided text.
         *
         * @param value title search text
         * @return this builder
         */
        public Builder titleContains(String value) {
            this.titleContains = value;
            return this;
        }

        /**
         * Filters changes whose description contains the provided text.
         *
         * @param value description search text
         * @return this builder
         */
        public Builder descriptionContains(String value) {
            this.descriptionContains = value;
            return this;
        }

        /**
         * Filters changes created on or after the given timestamp.
         *
         * @param value lower creation timestamp
         * @return this builder
         */
        public Builder createdAfter(Instant value) {
            this.createdAfter = value;
            return this;
        }

        /**
         * Filters changes created on or before the given timestamp.
         *
         * @param value upper creation timestamp
         * @return this builder
         */
        public Builder createdBefore(Instant value) {
            this.createdBefore = value;
            return this;
        }

        /**
         * Builds the change filter.
         *
         * @return change filter
         */
        public ChangeFilter build() {
            return new ChangeFilter(
                    status,
                    riskLevel,
                    riskScoreMin,
                    riskScoreMax,
                    probability,
                    impactLevel,
                    changeLeadId,
                    clientCampusId,
                    ownerCampusId,
                    keyContains,
                    titleContains,
                    descriptionContains,
                    createdAfter,
                    createdBefore
            );
        }
    }
}
