package org.dxc.changeservice.change.features.queries.filter_changes.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.common.projections.ChangeSummaryProjection;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeFilter;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;
import org.dxc.changeservice.seedwork.query.pagination.SortQuery;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("FilterChangesJpa persistence adapter")
@Import(FilterChangesJpa.class)
class FilterChangesJpaTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private FilterChangesJpa adapter;

    @Test
    void given_filter_when_filtering_changes_then_predicate_sort_and_summary_projection_are_applied() {
        UUID matchingCriticalId = UUID.randomUUID();
        UUID matchingHighId = UUID.randomUUID();
        UUID wrongStatusId = UUID.randomUUID();
        insertChange(matchingCriticalId, "CHG-202605-0001", "Gateway critical rollout", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"), null,
                Probability.VERY_LIKELY, ImpactLevel.CATASTROPHIC, 25, RiskLevel.CRITICAL, false);
        insertChange(matchingHighId, "CHG-202605-0002", "Gateway high rollout", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-25T09:00:00Z"), null,
                Probability.LIKELY, ImpactLevel.MAJOR, 16, RiskLevel.CRITICAL, false);
        insertChange(wrongStatusId, "CHG-202605-0003", "Gateway draft", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-05-25T10:00:00Z"), null,
                Probability.VERY_LIKELY, ImpactLevel.CATASTROPHIC, 25, RiskLevel.CRITICAL, false);
        insertAction(UUID.randomUUID(), matchingCriticalId, "Counted action", org.dxc.changeservice.change.domain.enums.ActionStatus.DRAFT,
                Instant.parse("2026-05-25T08:10:00Z"));

        ChangeFilter filter = ChangeFilter.builder()
                .status(ChangeStatus.TEAM_REVIEW)
                .changeLeadId("lead-1")
                .titleContains("gateway")
                .riskScoreMin(16)
                .build();

        PageResult<ChangeSummaryProjection> result =
                adapter.filter(filter, PageQuery.of(0, 20, SortQuery.asc("riskScore")));

        assertThat(result.totalElements()).isEqualTo(2);
        assertThat(result.content()).extracting(ChangeSummaryProjection::getId)
                .containsExactly(matchingHighId, matchingCriticalId);
        assertThat(result.content().getLast().getActionCount()).isEqualTo(1);
    }
}
