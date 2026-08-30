package org.dxc.changeservice.platform.outbox.features.commands.cleanup_published_outbox_events.application;

import org.dxc.changeservice.platform.outbox.features.commands.cleanup_published_outbox_events.application.CleanupPublishedOutboxEventsCommand;
import org.dxc.changeservice.platform.outbox.features.commands.cleanup_published_outbox_events.application.CleanupPublishedOutboxEventsHandler;
import org.dxc.changeservice.platform.outbox.features.commands.cleanup_published_outbox_events.application.port.out.ICleanupPublishedOutboxEvents;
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

@DisplayName("Cleanup published outbox events feature")
@ExtendWith(MockitoExtension.class)
class CleanupPublishedOutboxEventsHandlerTest {

    @Mock
    private ICleanupPublishedOutboxEvents cleanupPublishedOutboxEvents;

    @InjectMocks
    private CleanupPublishedOutboxEventsHandler handler;

    @Test
    void given_retention_days_when_cleanup_runs_then_write_model_receives_cutoff() {
        Instant beforeHandle = Instant.now().minusSeconds(7 * 24 * 60 * 60);
        when(cleanupPublishedOutboxEvents.cleanupPublishedOutboxEvents(any(Instant.class))).thenReturn(2);

        handler.handle(new CleanupPublishedOutboxEventsCommand(7));

        ArgumentCaptor<Instant> cutoffCaptor = ArgumentCaptor.forClass(Instant.class);
        verify(cleanupPublishedOutboxEvents).cleanupPublishedOutboxEvents(cutoffCaptor.capture());
        assertThat(cutoffCaptor.getValue())
                .isAfterOrEqualTo(beforeHandle)
                .isBeforeOrEqualTo(Instant.now().minusSeconds(7 * 24 * 60 * 60).plusSeconds(1));
    }
}
