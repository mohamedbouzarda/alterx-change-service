package org.dxc.changeservice.change.features.commands.start_change_execution.adapter.in.messaging.consumer;

import org.dxc.changeservice.change.features.commands.start_change_execution.application.StartChangeExecutionCommand;
import org.dxc.changeservice.change.features.commands.start_change_execution.application.port.in.IStartChangeExecution;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@DisplayName("ChangeExecutionStartedEventConsumer messaging adapter")
class ChangeExecutionStartedEventConsumerTest {

    @Test
    void given_execution_started_message_when_consumed_then_start_execution_command_is_sent() {
        IStartChangeExecution handler = mock(IStartChangeExecution.class);
        ChangeExecutionStartedEventConsumer consumer = new ChangeExecutionStartedEventConsumer(handler);
        String eventId = UUID.randomUUID().toString();
        UUID changeId = UUID.randomUUID();

        consumer.onExecutionStarted(new ChangeExecutionStartedMessage(eventId, changeId.toString(), Instant.now()));

        ArgumentCaptor<StartChangeExecutionCommand> captor =
                ArgumentCaptor.forClass(StartChangeExecutionCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
    }
}
