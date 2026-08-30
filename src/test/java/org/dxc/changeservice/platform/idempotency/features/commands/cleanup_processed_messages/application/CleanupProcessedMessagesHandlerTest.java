package org.dxc.changeservice.platform.idempotency.features.commands.cleanup_processed_messages.application;

import org.dxc.changeservice.platform.idempotency.features.commands.cleanup_processed_messages.application.CleanupProcessedMessagesCommand;
import org.dxc.changeservice.platform.idempotency.features.commands.cleanup_processed_messages.application.CleanupProcessedMessagesHandler;
import org.dxc.changeservice.platform.idempotency.features.commands.cleanup_processed_messages.application.port.out.ICleanupProcessedMessages;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Cleanup processed messages feature")
@ExtendWith(MockitoExtension.class)
class CleanupProcessedMessagesHandlerTest {

    @Mock
    private ICleanupProcessedMessages cleanupProcessedMessages;

    @InjectMocks
    private CleanupProcessedMessagesHandler handler;

    @Test
    void given_retention_days_when_cleanup_runs_then_write_model_receives_cutoff() {
        Instant beforeHandle = Instant.now().minusSeconds(14 * 24 * 60 * 60);
        when(cleanupProcessedMessages.cleanupProcessedMessagesBefore(any(Instant.class))).thenReturn(4);

        handler.handle(new CleanupProcessedMessagesCommand(14));

        ArgumentCaptor<Instant> cutoffCaptor = ArgumentCaptor.forClass(Instant.class);
        verify(cleanupProcessedMessages).cleanupProcessedMessagesBefore(cutoffCaptor.capture());
        assertThat(cutoffCaptor.getValue())
                .isAfterOrEqualTo(beforeHandle)
                .isBeforeOrEqualTo(Instant.now().minusSeconds(14 * 24 * 60 * 60).plusSeconds(1));
    }
}
