package org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.application;

import org.dxc.changeservice.platform.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.platform.outbox.domain.repository.IOutboxEventRepository;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.application.CreateOutboxEventCommand;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.application.CreateOutboxEventHandler;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Create outbox event feature")
@ExtendWith(MockitoExtension.class)
class CreateOutboxEventHandlerTest {

    @Mock
    private IOutboxEventRepository outboxEventRepository;

    @InjectMocks
    private CreateOutboxEventHandler handler;


    @Test
    void given_valid_command_when_create_outbox_event_then_event_is_saved_and_id_is_returned() {
        UUID id = UUID.randomUUID();
        UUID aggregateId = UUID.randomUUID();
        Instant occurredOn = Instant.parse("2026-05-25T08:00:00Z");
        when(outboxEventRepository.save(any(OutboxEvent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UUID savedId = handler.handle(new CreateOutboxEventCommand(
                id, "ChangeCreatedEvent", aggregateId, "{\"changeId\":\"" + aggregateId + "\"}", occurredOn));

        ArgumentCaptor<OutboxEvent> captor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(outboxEventRepository).save(captor.capture());
        assertThat(savedId).isEqualTo(id);
        assertThat(captor.getValue().isPublished()).isFalse();
        assertThat(captor.getValue().getEventType().value()).isEqualTo("ChangeCreatedEvent");
        assertThat(captor.getValue().getAggregateId().value()).isEqualTo(aggregateId);
        assertThat(captor.getValue().getPayload().value()).isEqualTo("{\"changeId\":\"" + aggregateId + "\"}");
        assertThat(captor.getValue().getOccurredOn().value()).isEqualTo(occurredOn);
    }

    @Test
    void given_invalid_event_type_when_create_outbox_event_then_event_is_not_saved() {
        assertThatThrownBy(() -> handler.handle(new CreateOutboxEventCommand(
                UUID.randomUUID(), " ", UUID.randomUUID(), "{}", Instant.parse("2026-05-25T08:00:00Z"))))
                .isInstanceOf(InvalidValueObjectException.class);
        verifyNoInteractions(outboxEventRepository);
    }
}
