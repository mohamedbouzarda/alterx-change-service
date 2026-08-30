package org.dxc.changeservice.platform.config;

import org.dxc.changeservice.platform.config.TransactionalDecoratorProcessorConfig;
import org.dxc.changeservice.shared.application.ports.in.IReturnCommandHandler;
import org.dxc.changeservice.shared.application.ports.in.IVoidCommandHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("TransactionalDecoratorProcessorConfig")
class TransactionalDecoratorProcessorConfigTest {

    @SuppressWarnings("unchecked")
    private final ObjectProvider<TransactionTemplate> provider = mock(ObjectProvider.class);
    private final TransactionTemplate transactionTemplate = mock(TransactionTemplate.class);

    @Test
    void given_non_command_bean_when_processed_then_original_bean_is_returned() {
        TransactionalDecoratorProcessorConfig processor = new TransactionalDecoratorProcessorConfig(provider);
        String nonCommandBean = "plain-string-bean";

        Object result = processor.postProcessAfterInitialization(nonCommandBean, "testBean");

        assertThat(result).isSameAs(nonCommandBean);
    }

    @Test
    @SuppressWarnings("unchecked")
    void given_return_command_handler_when_processed_then_transactional_proxy_is_returned() {
        when(provider.getObject()).thenReturn(transactionTemplate);
        when(transactionTemplate.execute(any())).thenAnswer(invocation -> {
            TransactionCallback<?> callback = invocation.getArgument(0);
            return callback.doInTransaction(mock(TransactionStatus.class));
        });

        TransactionalDecoratorProcessorConfig processor = new TransactionalDecoratorProcessorConfig(provider);
        TestReturnCommandHandler handler = new TestReturnCommandHandler();

        Object proxy = processor.postProcessAfterInitialization(handler, "returnCommandHandler");

        assertThat(proxy).isNotSameAs(handler);
        assertThat(proxy).isInstanceOf(IReturnCommandHandler.class);

        IReturnCommandHandler<String, String> proxiedHandler = (IReturnCommandHandler<String, String>) proxy;
        String result = proxiedHandler.handle("input");

        assertThat(result).isEqualTo("PROCESSED: input");
    }

    @Test
    @SuppressWarnings("unchecked")
    void given_void_command_handler_when_processed_then_transactional_proxy_executes_successfully() {
        when(provider.getObject()).thenReturn(transactionTemplate);
        when(transactionTemplate.execute(any())).thenAnswer(invocation -> {
            TransactionCallback<?> callback = invocation.getArgument(0);
            return callback.doInTransaction(mock(TransactionStatus.class));
        });

        TransactionalDecoratorProcessorConfig processor = new TransactionalDecoratorProcessorConfig(provider);
        TestVoidCommandHandler handler = new TestVoidCommandHandler();

        Object proxy = processor.postProcessAfterInitialization(handler, "voidCommandHandler");

        assertThat(proxy).isNotSameAs(handler);
        assertThat(proxy).isInstanceOf(IVoidCommandHandler.class);

        IVoidCommandHandler<String> proxiedHandler = (IVoidCommandHandler<String>) proxy;
        proxiedHandler.handle("void-input");

        assertThat(handler.executed).isTrue();
    }

    @Test
    @SuppressWarnings("unchecked")
    void given_command_handler_throwing_runtime_exception_when_handled_then_exception_propagates_natively() {
        when(provider.getObject()).thenReturn(transactionTemplate);
        when(transactionTemplate.execute(any())).thenAnswer(invocation -> {
            TransactionCallback<?> callback = invocation.getArgument(0);
            return callback.doInTransaction(mock(TransactionStatus.class));
        });

        TransactionalDecoratorProcessorConfig processor = new TransactionalDecoratorProcessorConfig(provider);
        FailingCommandHandler handler = new FailingCommandHandler();

        Object proxy = processor.postProcessAfterInitialization(handler, "failingHandler");
        IVoidCommandHandler<String> proxiedHandler = (IVoidCommandHandler<String>) proxy;

        assertThatThrownBy(() -> proxiedHandler.handle("fail"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Handler failed");
    }

    private static class TestReturnCommandHandler implements IReturnCommandHandler<String, String> {
        @Override
        public String handle(String command) {
            return "PROCESSED: " + command;
        }
    }

    private static class TestVoidCommandHandler implements IVoidCommandHandler<String> {
        boolean executed = false;

        @Override
        public void handle(String command) {
            this.executed = true;
        }
    }

    private static class FailingCommandHandler implements IVoidCommandHandler<String> {
        @Override
        public void handle(String command) {
            throw new IllegalStateException("Handler failed");
        }
    }
}
