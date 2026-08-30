package org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.adapter.in;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.adapter.in.IdempotentConsumer;
import org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.adapter.in.IdempotentConsumerAspect;
import org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.application.TryMarkAsProcessedCommand;
import org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.application.port.in.ITryMarkAsProcessedHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionOperations;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("IdempotentConsumerAspect messaging adapter")
class IdempotentConsumerAspectTest {

    @Test
    void given_new_message_when_deduplicated_then_join_point_proceeds() throws Throwable {
        ITryMarkAsProcessedHandler handler = mock(ITryMarkAsProcessedHandler.class);
        IdempotentConsumerAspect aspect = new IdempotentConsumerAspect(handler, directTransactionOperations());
        SampleConsumer target = new SampleConsumer();
        ProceedingJoinPoint joinPoint = joinPoint(target, message("change-1"), "processed");
        when(handler.handle(any(TryMarkAsProcessedCommand.class))).thenReturn(false);

        Object result = aspect.deduplicate(joinPoint, annotation("'sample-' + #p0.changeId()"));

        ArgumentCaptor<TryMarkAsProcessedCommand> captor =
                ArgumentCaptor.forClass(TryMarkAsProcessedCommand.class);
        verify(handler).handle(captor.capture());
        verify(joinPoint).proceed();
        assertThat(captor.getValue().messageId()).isEqualTo("sample-change-1");
        assertThat(result).isEqualTo("processed");
    }

    @Test
    void given_duplicate_message_when_deduplicated_then_join_point_is_skipped() throws Throwable {
        ITryMarkAsProcessedHandler handler = mock(ITryMarkAsProcessedHandler.class);
        IdempotentConsumerAspect aspect = new IdempotentConsumerAspect(handler, directTransactionOperations());
        ProceedingJoinPoint joinPoint = joinPoint(new SampleConsumer(), message("change-1"), "processed");
        when(handler.handle(any(TryMarkAsProcessedCommand.class))).thenReturn(true);

        Object result = aspect.deduplicate(joinPoint, annotation("'sample-' + #p0.changeId()"));

        assertThat(result).isNull();
        verify(joinPoint, never()).proceed();
    }

    @Test
    void given_blank_key_expression_when_deduplicated_then_exception_is_thrown() throws Throwable {
        ITryMarkAsProcessedHandler handler = mock(ITryMarkAsProcessedHandler.class);
        IdempotentConsumerAspect aspect = new IdempotentConsumerAspect(handler, directTransactionOperations());
        ProceedingJoinPoint joinPoint = joinPoint(new SampleConsumer(), message("change-1"), "processed");

        assertThatThrownBy(() -> aspect.deduplicate(joinPoint, annotation("''")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("@IdempotentConsumer key must resolve to a non-empty String");
    }

    @Test
    void given_join_point_checked_exception_when_deduplicated_then_original_exception_is_rethrown() throws Throwable {
        ITryMarkAsProcessedHandler handler = mock(ITryMarkAsProcessedHandler.class);
        IdempotentConsumerAspect aspect = new IdempotentConsumerAspect(handler, directTransactionOperations());
        ProceedingJoinPoint joinPoint = joinPoint(new SampleConsumer(), message("change-1"), "processed");
        Exception failure = new Exception("consumer failed");
        when(handler.handle(any(TryMarkAsProcessedCommand.class))).thenReturn(false);
        when(joinPoint.proceed()).thenThrow(failure);

        assertThatThrownBy(() -> aspect.deduplicate(joinPoint, annotation("'sample-' + #p0.changeId()")))
                .isSameAs(failure);
    }

    private static IdempotentConsumer annotation(String key) {
        return new IdempotentConsumer() {
            @Override
            public String key() {
                return key;
            }

            @Override
            public Class<IdempotentConsumer> annotationType() {
                return IdempotentConsumer.class;
            }
        };
    }

    private static ProceedingJoinPoint joinPoint(SampleConsumer target, SampleMessage message, Object result)
            throws Throwable {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        MethodSignature signature = mock(MethodSignature.class);
        Method method = SampleConsumer.class.getMethod("consume", SampleMessage.class);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(joinPoint.getTarget()).thenReturn(target);
        when(joinPoint.getArgs()).thenReturn(new Object[]{message});
        when(joinPoint.proceed()).thenReturn(result);
        when(signature.getMethod()).thenReturn(method);
        return joinPoint;
    }

    private static TransactionOperations directTransactionOperations() {
        return new TransactionOperations() {
            @Override
            public <T> T execute(TransactionCallback<T> action) throws TransactionException {
                return action.doInTransaction(null);
            }
        };
    }

    private static SampleMessage message(String changeId) {
        return new SampleMessage(changeId);
    }

    private record SampleMessage(String changeId) {
    }

    private static final class SampleConsumer {
        public String consume(SampleMessage message) {
            return "processed";
        }
    }
}
