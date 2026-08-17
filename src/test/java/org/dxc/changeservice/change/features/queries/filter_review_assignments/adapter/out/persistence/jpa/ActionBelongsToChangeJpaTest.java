package org.dxc.changeservice.change.features.queries.filter_review_assignments.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Action hierarchy JPA adapter")
@Import(ActionBelongsToChangeJpa.class)
class ActionBelongsToChangeJpaTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private ActionBelongsToChangeJpa adapter;

    @Test
    void given_action_belonging_to_change_when_checking_hierarchy_then_returns_true() {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        insertChange(changeId, "CHG-202608-0001", "Parent", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-08-01T08:00:00Z"));
        insertAction(actionId, changeId, "Action", ActionStatus.IN_REVIEW,
                Instant.parse("2026-08-01T09:00:00Z"));

        assertThat(adapter.existsByIdAndChangeId(actionId, changeId)).isTrue();
    }

    @Test
    void given_action_belonging_to_another_change_when_checking_hierarchy_then_returns_false() {
        UUID parentChangeId = UUID.randomUUID();
        UUID otherChangeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        insertChange(parentChangeId, "CHG-202608-0001", "Parent", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-08-01T08:00:00Z"));
        insertChange(otherChangeId, "CHG-202608-0002", "Other", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-08-01T08:10:00Z"));
        insertAction(actionId, otherChangeId, "Action", ActionStatus.IN_REVIEW,
                Instant.parse("2026-08-01T09:00:00Z"));

        assertThat(adapter.existsByIdAndChangeId(actionId, parentChangeId)).isFalse();
    }
}
