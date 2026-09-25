package org.dxc.changeservice.change.features.commands.restore_changes.adapter.out.persistence.jdbc;

import org.dxc.changeservice.change.features.commands.restore_changes.application.port.out.IRestoreChanges;
import org.dxc.changeservice.change.features.commands.restore_changes.application.port.out.RestoreChangesCandidate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * JDBC persistence adapter for the bulk Change restoration use case.
 */
@Repository
public class RestoreChangesPersistenceJdbc implements IRestoreChanges {

    private final JdbcTemplate jdbcTemplate;

    public RestoreChangesPersistenceJdbc(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<RestoreChangesCandidate> findRestorablesByIds(List<UUID> changeIds) {
        if (changeIds.isEmpty()) {
            return List.of();
        }

        return jdbcTemplate.query(
                "SELECT id, change_key, change_lead_id FROM changes "
                        + "WHERE id IN (" + placeholders(changeIds.size()) + ") AND is_deleted = true",
                this::toCandidate,
                changeIds.toArray()
        );
    }

    @Override
    public void restoreByIds(List<UUID> changeIds) {
        if (changeIds.isEmpty()) {
            return;
        }

        int updatedRows = jdbcTemplate.update(
                "UPDATE changes SET is_deleted = false, deleted_at = NULL, deleted_by = NULL "
                        + "WHERE id IN (" + placeholders(changeIds.size()) + ") AND is_deleted = true",
                changeIds.toArray()
        );
        if (updatedRows != changeIds.size()) {
            throw new IllegalStateException("One or more restorable changes were not found.");
        }
    }

    private String placeholders(int count) {
        return String.join(", ", Collections.nCopies(count, "?"));
    }

    private RestoreChangesCandidate toCandidate(ResultSet resultSet, int rowNumber) throws SQLException {
        return new RestoreChangesCandidate(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("change_key"),
                resultSet.getString("change_lead_id")
        );
    }
}
