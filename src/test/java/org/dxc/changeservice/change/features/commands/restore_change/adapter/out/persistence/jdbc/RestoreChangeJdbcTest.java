package org.dxc.changeservice.change.features.commands.restore_change.adapter.out.persistence.jdbc;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.commands.restore_change.application.port.out.RestoreChangeCandidate;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RestoreChangeJdbc")
@Import(RestoreChangeJdbc.class)
class RestoreChangeJdbcTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private RestoreChangeJdbc restoreChange;

    @Test
    void given_deleted_and_active_changes_when_restorable_change_is_loaded_then_only_the_flat_deleted_candidate_is_returned() {
        UUID deletedChangeId = UUID.randomUUID();
        UUID activeChangeId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-05-25T08:00:00Z");
        insertChange(deletedChangeId, "CHG-202605-9931", "Deleted change", ChangeStatus.CANCELLED,
                "change-lead-1", createdAt, Probability.POSSIBLE, ImpactLevel.MAJOR, 12, RiskLevel.HIGH, true);
        insertChange(activeChangeId, "CHG-202605-9932", "Active change", ChangeStatus.DRAFT,
                "change-lead-1", createdAt);

        assertThat(restoreChange.findRestorableById(deletedChangeId))
                .contains(new RestoreChangeCandidate(deletedChangeId, "CHG-202605-9931", "change-lead-1"));
        assertThat(restoreChange.findRestorableById(activeChangeId)).isEmpty();
    }

    @Test
    void given_a_deleted_change_when_restored_then_its_soft_delete_fields_are_cleared() {
        UUID changeId = UUID.randomUUID();
        insertChange(changeId, "CHG-202605-9933", "Deleted change", ChangeStatus.CANCELLED,
                "change-lead-1", Instant.parse("2026-05-25T08:00:00Z"),
                Probability.POSSIBLE, ImpactLevel.MAJOR, 12, RiskLevel.HIGH, true);

        restoreChange.restoreById(changeId);

        assertThat(jdbcTemplate.queryForObject(
                "SELECT is_deleted FROM changes WHERE id = ?", Boolean.class, changeId)).isFalse();
    }
}
