package org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.adapter.out.persistence.jdbc;

import org.dxc.changeservice.testsupport.PostgresJdbcAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("HardDeleteExpiredChangesJdbc persistence adapter")
@Import(HardDeleteExpiredChangesJdbc.class)
class HardDeleteExpiredChangesJdbcTest extends PostgresJdbcAdapterTestSupport {

    @Autowired
    private HardDeleteExpiredChangesJdbc adapter;

    @Test
    void given_deleted_and_active_changes_when_hard_delete_runs_then_only_expired_deleted_changes_are_removed() {
        UUID expiredDeletedChangeId = insertChange(true, Instant.now().minusSeconds(40L * 24 * 60 * 60));
        UUID recentDeletedChangeId = insertChange(true, Instant.now().minusSeconds(5L * 24 * 60 * 60));
        UUID activeChangeId = insertChange(false, null);

        int deleted = adapter.hardDelete(30);

        assertThat(deleted).isEqualTo(1);
        assertThat(changeExists(expiredDeletedChangeId)).isFalse();
        assertThat(changeExists(recentDeletedChangeId)).isTrue();
        assertThat(changeExists(activeChangeId)).isTrue();
    }

    private UUID insertChange(boolean deleted, Instant deletedAt) {
        UUID id = UUID.randomUUID();
        jdbcTemplate.update("""
                INSERT INTO changes (
                    id, version, created_at, deleted_at, is_deleted, change_key, title, description,
                    status, probability, impact_level, risk_score, risk_level, change_lead_id,
                    client_campus_id, owner_campus_id
                )
                VALUES (?, 0, CURRENT_TIMESTAMP, ?, ?, ?, 'ERP rollout', 'description',
                    'DRAFT', 'POSSIBLE', 'MAJOR', 12, 'HIGH', 'change-lead-1', 'campus-1', 'owner-campus-1')
                """,
                id,
                deletedAt == null ? null : Timestamp.from(deletedAt),
                deleted,
                "CHG-202606-" + id.toString().substring(0, 4));
        return id;
    }

    private boolean changeExists(UUID id) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM changes WHERE id = ?)",
                Boolean.class,
                id));
    }
}
