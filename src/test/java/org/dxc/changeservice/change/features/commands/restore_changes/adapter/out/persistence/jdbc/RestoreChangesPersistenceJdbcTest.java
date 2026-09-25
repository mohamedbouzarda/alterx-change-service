package org.dxc.changeservice.change.features.commands.restore_changes.adapter.out.persistence.jdbc;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.commands.restore_changes.application.port.out.RestoreChangesCandidate;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RestoreChangesPersistenceJdbc")
@Import(RestoreChangesPersistenceJdbc.class)
class RestoreChangesPersistenceJdbcTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private RestoreChangesPersistenceJdbc persistence;

    @Test
    void given_deleted_and_active_changes_when_restorables_are_loaded_then_only_flat_deleted_candidates_are_returned() {
        UUID deletedChangeId = UUID.randomUUID();
        UUID activeChangeId = UUID.randomUUID();
        insertChange(deletedChangeId, "CHG-202605-9911", "Deleted change", ChangeStatus.CANCELLED,
                "change-lead-1", Instant.parse("2026-05-25T08:00:00Z"),
                Probability.POSSIBLE,
                ImpactLevel.MAJOR,
                12,
                RiskLevel.HIGH,
                true);
        insertChange(activeChangeId, "CHG-202605-9912", "Active change", ChangeStatus.DRAFT,
                "change-lead-1", Instant.parse("2026-05-25T08:00:00Z"));

        List<RestoreChangesCandidate> candidates = persistence.findRestorablesByIds(
                List.of(deletedChangeId, activeChangeId, UUID.randomUUID()));

        assertThat(candidates).containsExactly(new RestoreChangesCandidate(
                deletedChangeId,
                "CHG-202605-9911",
                "change-lead-1"));
    }

    @Test
    void given_deleted_changes_when_restored_in_bulk_then_all_soft_delete_flags_are_cleared() {
        UUID firstChangeId = UUID.randomUUID();
        UUID secondChangeId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-05-25T08:00:00Z");
        insertChange(firstChangeId, "CHG-202605-9921", "First deleted change", ChangeStatus.DRAFT,
                "change-lead-1", createdAt,
                Probability.POSSIBLE,
                ImpactLevel.MAJOR,
                12,
                RiskLevel.HIGH,
                true);
        insertChange(secondChangeId, "CHG-202605-9922", "Second deleted change", ChangeStatus.CANCELLED,
                "change-lead-1", createdAt,
                Probability.POSSIBLE,
                ImpactLevel.MAJOR,
                12,
                RiskLevel.HIGH,
                true);

        persistence.restoreByIds(List.of(firstChangeId, secondChangeId));

        assertThat(jdbcTemplate.queryForList(
                "SELECT id FROM changes WHERE id IN (?, ?) AND is_deleted = true",
                UUID.class,
                firstChangeId,
                secondChangeId)).isEmpty();
    }
}
