package org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.adapter.out.persistence.jdbc;

import org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.adapter.out.persistence.jdbc.TryMarkAsProcessedJdbc;
import org.dxc.changeservice.testsupport.PostgresJdbcAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("TryMarkAsProcessedJdbc persistence adapter")
@Import(TryMarkAsProcessedJdbc.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class TryMarkAsProcessedJdbcTest extends PostgresJdbcAdapterTestSupport {

    @Autowired
    private TryMarkAsProcessedJdbc adapter;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void given_unseen_message_when_marked_processed_then_false_is_returned_and_row_is_inserted() {
        boolean alreadyProcessed = adapter.tryMarkAsProcessed("message-1");

        assertThat(alreadyProcessed).isFalse();
        assertThat(processedMessageExists("message-1")).isTrue();
    }

    @Test
    void given_duplicate_message_when_marked_processed_then_true_is_returned() {
        adapter.tryMarkAsProcessed("message-1");

        boolean alreadyProcessed = adapter.tryMarkAsProcessed("message-1");

        assertThat(alreadyProcessed).isTrue();
        assertThat(countProcessedMessages("message-1")).isEqualTo(1);
    }

    @Test
    void given_concurrent_duplicate_messages_when_marked_processed_then_only_one_insert_succeeds() throws Exception {
        int attemptCount = 8;
        CountDownLatch ready = new CountDownLatch(attemptCount);
        CountDownLatch start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(attemptCount)) {
            List<Callable<Boolean>> attempts = new ArrayList<>();
            for (int i = 0; i < attemptCount; i++) {
                attempts.add(() -> {
                    ready.countDown();
                    start.await();
                    return adapter.tryMarkAsProcessed("message-concurrent");
                });
            }

            List<Future<Boolean>> futures = attempts.stream()
                    .map(executor::submit)
                    .toList();
            ready.await();
            start.countDown();

            List<Boolean> alreadyProcessedResults = new ArrayList<>();
            for (Future<Boolean> future : futures) {
                alreadyProcessedResults.add(future.get());
            }

            assertThat(alreadyProcessedResults).containsOnlyOnce(false);
            assertThat(alreadyProcessedResults).filteredOn(Boolean.TRUE::equals).hasSize(attemptCount - 1);
            assertThat(countProcessedMessages("message-concurrent")).isEqualTo(1);
        }
    }

    @Test
    void given_outer_transaction_rolls_back_when_marked_processed_then_processed_marker_is_rolled_back() {
        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);

        assertThatThrownBy(() -> transactionTemplate.executeWithoutResult(status -> {
            adapter.tryMarkAsProcessed("message-rollback");
            throw new RuntimeException("outer transaction failed");
        })).isInstanceOf(RuntimeException.class);

        assertThat(processedMessageExists("message-rollback")).isFalse();
    }

    private boolean processedMessageExists(String messageId) {
        return countProcessedMessages(messageId) == 1;
    }

    private int countProcessedMessages(String messageId) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM processed_messages WHERE message_id = ?",
                Integer.class,
                messageId);
    }
}
