package org.dxc.changeservice.platform.outbox.features.commands.cleanup_published_outbox_events.adapter.in.scheduler;

import org.dxc.changeservice.platform.outbox.features.commands.cleanup_published_outbox_events.adapter.in.scheduler.CleanupPublishedOutboxEventsJob;
import org.dxc.changeservice.platform.outbox.features.commands.cleanup_published_outbox_events.application.CleanupPublishedOutboxEventsCommand;
import org.dxc.changeservice.platform.outbox.features.commands.cleanup_published_outbox_events.application.port.in.ICleanupPublishedOutboxEventsHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@DisplayName("CleanupPublishedOutboxEventsJob scheduler adapter")
class CleanupPublishedOutboxEventsJobTest {

    @Test
    void given_retention_days_when_job_runs_then_handler_receives_cleanup_command() {
        ICleanupPublishedOutboxEventsHandler handler = mock(ICleanupPublishedOutboxEventsHandler.class);
        CleanupPublishedOutboxEventsJob job = new CleanupPublishedOutboxEventsJob(handler, 14);

        job.cleanupPublishedOutboxEvents();

        ArgumentCaptor<CleanupPublishedOutboxEventsCommand> captor =
                ArgumentCaptor.forClass(CleanupPublishedOutboxEventsCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().retentionDays()).isEqualTo(14);
    }
}
