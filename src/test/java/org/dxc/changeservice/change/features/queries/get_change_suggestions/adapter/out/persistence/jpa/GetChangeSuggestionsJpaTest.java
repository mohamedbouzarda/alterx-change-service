package org.dxc.changeservice.change.features.queries.get_change_suggestions.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeReadScope;
import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.projections.ChangeSuggestionProjection;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("GetChangeSuggestionsJpa persistence adapter")
@Import(GetChangeSuggestionsJpa.class)
class GetChangeSuggestionsJpaTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private GetChangeSuggestionsJpa adapter;

    @Test
    void given_changes_with_different_match_types_when_suggestions_queried_then_ranked_in_specified_order() {
        UUID exactKeyId = UUID.randomUUID();
        UUID prefixKeyId = UUID.randomUUID();
        UUID containsKeyId = UUID.randomUUID();
        UUID prefixTitleId = UUID.randomUUID();
        UUID containsTitleId = UUID.randomUUID();
        UUID noMatchId = UUID.randomUUID();

        // Query term: "net"
        // 1. Exact key match
        insertChange(exactKeyId, "NET", "General overhaul", ChangeStatus.DRAFT, "lead-1",
                Instant.parse("2026-09-01T10:00:00Z"));

        // 2. Prefix key match
        insertChange(prefixKeyId, "NET-2026-0001", "Database upgrade", ChangeStatus.DRAFT, "lead-1",
                Instant.parse("2026-09-01T10:00:00Z"));

        // 3. Contains key match
        insertChange(containsKeyId, "CHG-NET-0001", "Security patch", ChangeStatus.DRAFT, "lead-1",
                Instant.parse("2026-09-01T10:00:00Z"));

        // 4. Prefix title match
        insertChange(prefixTitleId, "CHG-2026-0004", "Network router configuration", ChangeStatus.DRAFT, "lead-1",
                Instant.parse("2026-09-01T10:00:00Z"));

        // 5. Contains title match
        insertChange(containsTitleId, "CHG-2026-0005", "Updating intranet gateways", ChangeStatus.DRAFT, "lead-1",
                Instant.parse("2026-09-01T10:00:00Z"));

        // Non-matching change
        insertChange(noMatchId, "CHG-2026-0006", "Storage cluster cleanup", ChangeStatus.DRAFT, "lead-1",
                Instant.parse("2026-09-01T10:00:00Z"));

        List<ChangeSuggestionProjection> results = adapter.findSuggestions("net", 10, ChangeReadScope.fullAccess());

        assertThat(results).extracting(ChangeSuggestionProjection::id)
                .containsExactly(exactKeyId, prefixKeyId, containsKeyId, prefixTitleId, containsTitleId);
        assertThat(results).extracting(ChangeSuggestionProjection::changeKey)
                .containsExactly("NET", "NET-2026-0001", "CHG-NET-0001", "CHG-2026-0004", "CHG-2026-0005");
    }

    @Test
    void given_same_rank_matches_when_suggestions_queried_then_secondary_sort_is_newest_first() {
        UUID olderId = UUID.randomUUID();
        UUID newerId = UUID.randomUUID();

        insertChange(olderId, "CHG-2026-0010", "Network switch upgrade", ChangeStatus.DRAFT, "lead-1",
                Instant.parse("2026-09-01T10:00:00Z"));
        insertChange(newerId, "CHG-2026-0011", "Network firewall config", ChangeStatus.DRAFT, "lead-1",
                Instant.parse("2026-09-02T10:00:00Z"));

        List<ChangeSuggestionProjection> results = adapter.findSuggestions("network", 5, ChangeReadScope.fullAccess());

        assertThat(results).extracting(ChangeSuggestionProjection::id)
                .containsExactly(newerId, olderId);
    }

    @Test
    void given_more_matches_than_limit_when_suggestions_queried_then_respects_limit() {
        for (int i = 1; i <= 6; i++) {
            insertChange(UUID.randomUUID(), "CHG-NET-000" + i, "Title " + i, ChangeStatus.DRAFT, "lead-1",
                    Instant.parse("2026-09-01T10:00:00Z"));
        }

        List<ChangeSuggestionProjection> results = adapter.findSuggestions("net", 3, ChangeReadScope.fullAccess());

        assertThat(results).hasSize(3);
    }

    @Test
    void given_soft_deleted_change_when_suggestions_queried_then_excluded() {
        UUID activeId = UUID.randomUUID();
        UUID deletedId = UUID.randomUUID();

        insertChange(activeId, "CHG-2026-0020", "Active network rollout", ChangeStatus.DRAFT, "lead-1",
                Instant.parse("2026-09-01T10:00:00Z"),
                Probability.POSSIBLE, ImpactLevel.MAJOR, 12, RiskLevel.HIGH, false);
        insertChange(deletedId, "CHG-2026-0021", "Deleted network rollout", ChangeStatus.DRAFT, "lead-1",
                Instant.parse("2026-09-01T10:00:00Z"),
                Probability.POSSIBLE, ImpactLevel.MAJOR, 12, RiskLevel.HIGH, true);

        List<ChangeSuggestionProjection> results = adapter.findSuggestions("network", 10, ChangeReadScope.fullAccess());

        assertThat(results).extracting(ChangeSuggestionProjection::id)
                .containsExactly(activeId);
    }

    @Test
    void given_read_scope_when_suggestions_queried_then_only_accessible_changes_are_returned() {
        UUID myChangeId = UUID.randomUUID();
        UUID otherChangeId = UUID.randomUUID();

        insertChange(myChangeId, "CHG-2026-0030", "Network update by lead-1", ChangeStatus.DRAFT, "lead-1",
                Instant.parse("2026-09-01T10:00:00Z"));
        insertChange(otherChangeId, "CHG-2026-0031", "Network update by lead-2", ChangeStatus.DRAFT, "lead-2",
                Instant.parse("2026-09-01T10:00:00Z"));

        ChangeReadScope lead1Scope = new ChangeReadScope("lead-1", "campus-1", true, false, false, false, false);
        List<ChangeSuggestionProjection> results = adapter.findSuggestions("network", 10, lead1Scope);

        assertThat(results).extracting(ChangeSuggestionProjection::id)
                .containsExactly(myChangeId);
    }

    @Test
    void given_team_lead_scope_when_suggestions_queried_then_only_assigned_changes_are_returned() {
        UUID assignedChangeId = UUID.randomUUID();
        UUID unassignedChangeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        insertChange(assignedChangeId, "CHG-2026-0040", "Network task assigned", ChangeStatus.TEAM_REVIEW, "lead-1",
                Instant.parse("2026-09-01T10:00:00Z"));
        insertChange(unassignedChangeId, "CHG-2026-0041", "Network task unassigned", ChangeStatus.TEAM_REVIEW, "lead-1",
                Instant.parse("2026-09-01T10:00:00Z"));

        insertAction(actionId, assignedChangeId, "Action 1", ActionStatus.IN_REVIEW, Instant.parse("2026-09-01T10:05:00Z"));
        insertReviewAssignment(UUID.randomUUID(), actionId, "team-lead-1", Instant.parse("2026-09-01T10:10:00Z"), null, null);

        ChangeReadScope teamLeadScope = new ChangeReadScope("team-lead-1", "campus-1", false, false, false, true, false);
        List<ChangeSuggestionProjection> results = adapter.findSuggestions("network", 10, teamLeadScope);

        assertThat(results).extracting(ChangeSuggestionProjection::id)
                .containsExactly(assignedChangeId);
    }
}
