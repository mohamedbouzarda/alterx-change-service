package org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.adapter.in.messaging;

import org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.application.MarkChangeAsScheduledCommand;
import org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.application.port.in.IMarkChangeAsScheduledHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@DisplayName("ScheduleConfirmedEventConsumer messaging adapter")
class ScheduleConfirmedEventConsumerTest {

    @Test
    void given_schedule_confirmed_message_when_consumed_then_mark_change_as_scheduled_command_is_sent() {
        IMarkChangeAsScheduledHandler handler = mock(IMarkChangeAsScheduledHandler.class);
        ScheduleConfirmedEventConsumer consumer = new ScheduleConfirmedEventConsumer(handler);
        String eventId = UUID.randomUUID().toString();
        UUID changeId = UUID.randomUUID();

        consumer.onScheduleConfirmed(new ScheduleConfirmedMessage(eventId, changeId.toString(), "schedule-1", Instant.now()));

        ArgumentCaptor<MarkChangeAsScheduledCommand> captor =
                ArgumentCaptor.forClass(MarkChangeAsScheduledCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().externalScheduleId()).isEqualTo("schedule-1");
    }
}
