package org.dxc.changeservice.change.features.commands.restore_change.adapter.out.persistence.jdbc;

import org.dxc.changeservice.change.features.commands.restore_change.application.port.out.IRestoreChange;
import org.dxc.changeservice.change.features.commands.restore_change.application.port.out.RestoreChangeCandidate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

/**
 * JDBC persistence adapter for the restore Change use case.
 */
@Repository
public class RestoreChangeJdbc implements IRestoreChange {

    private final JdbcTemplate jdbcTemplate;

    public RestoreChangeJdbc(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<RestoreChangeCandidate> findRestorableById(UUID changeId) {
        return jdbcTemplate.query(
                        "SELECT id, change_key, change_lead_id FROM changes WHERE id = ? AND is_deleted = true",
                        this::toCandidate,
                        changeId)
                .stream()
                .findFirst();
    }

    @Override
    public void restoreById(UUID changeId) {
        int updatedRows = jdbcTemplate.update(
                "UPDATE changes SET is_deleted = false, deleted_at = NULL, deleted_by = NULL "
                        + "WHERE id = ? AND is_deleted = true",
                changeId);
        if (updatedRows != 1) {
            throw new IllegalStateException("Restorable change was not found.");
        }
    }

    private RestoreChangeCandidate toCandidate(ResultSet resultSet, int rowNumber) throws SQLException {
        return new RestoreChangeCandidate(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("change_key"),
                resultSet.getString("change_lead_id"));
    }
}
