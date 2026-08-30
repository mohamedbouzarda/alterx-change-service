package org.dxc.changeservice.platform.idempotency.features.commands.cleanup_processed_messages.adapter.in.scheduler;

import org.dxc.changeservice.platform.idempotency.features.commands.cleanup_processed_messages.adapter.in.scheduler.CleanupProcessedMessagesJob;
import org.dxc.changeservice.platform.idempotency.features.commands.cleanup_processed_messages.application.CleanupProcessedMessagesCommand;
import org.dxc.changeservice.platform.idempotency.features.commands.cleanup_processed_messages.application.port.in.ICleanupProcessedMessagesHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@DisplayName("CleanupProcessedMessagesJob scheduler adapter")
class CleanupProcessedMessagesJobTest {

    @Test
    void given_retention_days_when_job_runs_then_handler_receives_cleanup_command() {
        ICleanupProcessedMessagesHandler handler = mock(ICleanupProcessedMessagesHandler.class);
        CleanupProcessedMessagesJob job = new CleanupProcessedMessagesJob(handler, 60);

        job.cleanupProcessedMessages();

        ArgumentCaptor<CleanupProcessedMessagesCommand> captor =
                ArgumentCaptor.forClass(CleanupProcessedMessagesCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().retentionDays()).isEqualTo(60);
    }
}
