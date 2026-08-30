package org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.adapter.in;

import org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.adapter.in.IdempotentConsumer;
import org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.adapter.in.IdempotentConsumerAspect;
import org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.adapter.out.persistence.jdbc.TryMarkAsProcessedJdbc;
import org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.application.TryMarkAsProcessedHandler;
import org.dxc.changeservice.testsupport.PostgresJdbcAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("IdempotentConsumerAspect Spring integration")
@Import({
        IdempotentConsumerAspect.class,
        TryMarkAsProcessedHandler.class,
        TryMarkAsProcessedJdbc.class,
        IdempotentConsumerAspectSpringIT.TestConsumer.class,
        IdempotentConsumerAspectSpringIT.AspectTransactionConfiguration.class
})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class IdempotentConsumerAspectSpringIT extends PostgresJdbcAdapterTestSupport {

    @Autowired
    private TestConsumer consumer;

    @Test
    void given_duplicate_message_when_consumer_is_proxied_then_second_call_is_skipped() {
        consumer.consume("message-1");
        consumer.consume("message-1");

        assertThat(consumer.invocationCount()).isEqualTo(1);
        assertThat(processedMessageCount("message-1")).isEqualTo(1);
    }

    @Test
    void given_consumer_failure_when_transaction_rolls_back_then_processed_marker_is_not_persisted() {
        assertThatThrownBy(() -> consumer.fail("message-rollback"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("consumer failed");

        assertThat(processedMessageCount("message-rollback")).isZero();
    }

    private int processedMessageCount(String messageId) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM processed_messages WHERE message_id = ?",
                Integer.class,
                messageId);
    }

    @Component
    static class TestConsumer {

        private final AtomicInteger invocationCount = new AtomicInteger();

        @IdempotentConsumer(key = "#p0")
        public void consume(String messageId) {
            invocationCount.incrementAndGet();
        }

        @IdempotentConsumer(key = "#p0")
        public void fail(String messageId) {
            throw new IllegalStateException("consumer failed");
        }

        int invocationCount() {
            return invocationCount.get();
        }
    }

    @Configuration
    @EnableAspectJAutoProxy
    static class AspectTransactionConfiguration {

        @Bean
        TransactionOperations transactionOperations(PlatformTransactionManager transactionManager) {
            return new TransactionTemplate(transactionManager);
        }
    }
}
