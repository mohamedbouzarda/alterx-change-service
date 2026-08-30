package org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.application;

import org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.application.TryMarkAsProcessedCommand;
import org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.application.TryMarkAsProcessedHandler;
import org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.application.port.out.ITryMarkAsProcessed;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Try mark as processed feature")
@ExtendWith(MockitoExtension.class)
class TryMarkAsProcessedHandlerTest {

    @Mock
    private ITryMarkAsProcessed tryMarkAsProcessed;

    @InjectMocks
    private TryMarkAsProcessedHandler handler;

    @Test
    void given_new_message_id_when_try_mark_as_processed_then_write_model_result_is_returned() {
        when(tryMarkAsProcessed.tryMarkAsProcessed("topic-message-1")).thenReturn(true);

        Boolean result = handler.handle(new TryMarkAsProcessedCommand("topic-message-1"));

        assertThat(result).isTrue();
        verify(tryMarkAsProcessed).tryMarkAsProcessed("topic-message-1");
    }

    @Test
    void given_duplicate_message_id_when_try_mark_as_processed_then_false_is_returned() {
        when(tryMarkAsProcessed.tryMarkAsProcessed("topic-message-1")).thenReturn(false);

        Boolean result = handler.handle(new TryMarkAsProcessedCommand("topic-message-1"));

        assertThat(result).isFalse();
        verify(tryMarkAsProcessed).tryMarkAsProcessed("topic-message-1");
    }
}
