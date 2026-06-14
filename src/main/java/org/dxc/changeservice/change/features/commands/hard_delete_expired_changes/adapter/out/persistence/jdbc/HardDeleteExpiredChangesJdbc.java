package org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.adapter.out.persistence.jdbc;

import org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.application.port.out.IHardDeleteExpiredChanges;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
/**
 * Outbound adapter supporting the hard delete expired changes jdbc feature.
 *
 * @author SAADEN Yassin
 */
public class HardDeleteExpiredChangesJdbc
        implements IHardDeleteExpiredChanges {

    private static final Logger log = LoggerFactory.getLogger(HardDeleteExpiredChangesJdbc.class);

    private final JdbcTemplate jdbcTemplate;

    public HardDeleteExpiredChangesJdbc(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int hardDelete(int retentionDays) {
        int deleted = jdbcTemplate.update("""
                    DELETE FROM changes
                    WHERE is_deleted = true
                      AND deleted_at < CURRENT_TIMESTAMP - (? * INTERVAL '1 day')
                """, retentionDays);
        log.info("Hard deleted {} soft-deleted change(s) older than retentionDays={}", deleted, retentionDays);
        return deleted;
    }
}
