package org.dxc.changeservice.platform.idempotency.features.commands.cleanup_processed_messages.adapter.out.persistence.jdbc;

import org.dxc.changeservice.platform.idempotency.features.commands.cleanup_processed_messages.adapter.out.persistence.jdbc.CleanupProcessedMessagesJdbc;
import org.dxc.changeservice.testsupport.PostgresJdbcAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.sql.Timestamp;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CleanupProcessedMessagesJdbc persistence adapter")
@Import(CleanupProcessedMessagesJdbc.class)
class CleanupProcessedMessagesJdbcTest extends PostgresJdbcAdapterTestSupport {

    @Autowired
    private CleanupProcessedMessagesJdbc adapter;

    @Test
    void given_processed_messages_when_cleanup_runs_then_only_messages_before_cutoff_are_deleted() {
        Instant cutoff = Instant.parse("2026-05-25T08:00:00Z");
        insertProcessedMessage("old-message", cutoff.minusSeconds(60));
        insertProcessedMessage("at-cutoff-message", cutoff);
        insertProcessedMessage("new-message", cutoff.plusSeconds(60));

        int deleted = adapter.cleanupProcessedMessagesBefore(cutoff);

        assertThat(deleted).isEqualTo(1);
        assertThat(processedMessageExists("old-message")).isFalse();
        assertThat(processedMessageExists("at-cutoff-message")).isTrue();
        assertThat(processedMessageExists("new-message")).isTrue();
    }

    private void insertProcessedMessage(String messageId, Instant processedAt) {
        jdbcTemplate.update(
                "INSERT INTO processed_messages (message_id, processed_at) VALUES (?, ?)",
                messageId,
                Timestamp.from(processedAt));
    }

    private boolean processedMessageExists(String messageId) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM processed_messages WHERE message_id = ?)",
                Boolean.class,
                messageId));
    }
}
