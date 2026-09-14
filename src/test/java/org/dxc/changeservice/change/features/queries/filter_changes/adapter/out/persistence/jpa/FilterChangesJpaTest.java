package org.dxc.changeservice.change.features.queries.filter_changes.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.shared.application.projections.ChangeSummaryProjection;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeFilter;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeReadScope;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.PageResult;
import org.dxc.changeservice.shared.pagination.SortQuery;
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
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"),
                Probability.VERY_LIKELY, ImpactLevel.CATASTROPHIC, 25, RiskLevel.CRITICAL, false);
        insertChange(matchingHighId, "CHG-202605-0002", "Gateway high rollout", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-25T09:00:00Z"),
                Probability.LIKELY, ImpactLevel.MAJOR, 16, RiskLevel.CRITICAL, false);
        insertChange(wrongStatusId, "CHG-202605-0003", "Gateway draft", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-05-25T10:00:00Z"),
                Probability.VERY_LIKELY, ImpactLevel.CATASTROPHIC, 25, RiskLevel.CRITICAL, false);
        insertAction(UUID.randomUUID(), matchingCriticalId, "Counted action", ActionStatus.DRAFT,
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

    @Test
    void given_team_lead_scope_when_filtering_changes_then_only_currently_assigned_changes_are_returned() {
        UUID assignedChangeId = UUID.randomUUID();
        UUID unassignedChangeId = UUID.randomUUID();
        UUID assignedActionId = UUID.randomUUID();
        UUID unassignedActionId = UUID.randomUUID();

        insertChange(assignedChangeId, "CHG-202605-0010", "Assigned change", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));
        insertChange(unassignedChangeId, "CHG-202605-0011", "Unassigned change", ChangeStatus.TEAM_REVIEW,
                "lead-2", Instant.parse("2026-05-25T09:00:00Z"));
        insertAction(assignedActionId, assignedChangeId, "Assigned action",
                ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-25T08:10:00Z"));
        insertAction(unassignedActionId, unassignedChangeId, "Unassigned action",
                ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-25T09:10:00Z"));
        insertReviewAssignment(UUID.randomUUID(), assignedActionId, "team-lead-1",
                Instant.parse("2026-05-25T08:15:00Z"), null, null);
        insertReviewAssignment(UUID.randomUUID(), unassignedActionId, "another-team-lead",
                Instant.parse("2026-05-25T09:15:00Z"), null, null);

        ChangeReadScope teamLeadScope = new ChangeReadScope(
                "team-lead-1", null, false, false, false, true, false);

        PageResult<ChangeSummaryProjection> result = adapter.filter(
                ChangeFilter.empty(), teamLeadScope, PageQuery.of(0, 20));

        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.content()).extracting(ChangeSummaryProjection::getId)
                .containsExactly(assignedChangeId);
    }

    @Test
    void given_partial_change_key_when_filtering_changes_then_only_matching_changes_are_returned() {
        UUID matchingChangeId = UUID.randomUUID();
        UUID otherChangeId = UUID.randomUUID();
        insertChange(matchingChangeId, "CHG-202605-0021", "Matching change", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));
        insertChange(otherChangeId, "CHG-202605-0022", "Other change", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-05-25T09:00:00Z"));

        PageResult<ChangeSummaryProjection> result = adapter.filter(
                ChangeFilter.builder().keyContains("0021").build(),
                ChangeReadScope.fullAccess(),
                PageQuery.of(0, 20, SortQuery.asc("key")));

        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.content()).extracting(ChangeSummaryProjection::getId)
                .containsExactly(matchingChangeId);
    }
}
