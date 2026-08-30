package org.dxc.changeservice.platform.outbox.features.commands.mark_outbox_event_published.application;

import org.dxc.changeservice.platform.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.platform.outbox.domain.repository.IOutboxEventRepository;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.AggregateId;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.EventType;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.OccurredOn;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.Payload;
import org.dxc.changeservice.platform.outbox.features.commands.mark_outbox_event_published.application.MarkOutboxEventPublishedCommand;
import org.dxc.changeservice.platform.outbox.features.commands.mark_outbox_event_published.application.MarkOutboxEventPublishedHandler;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Mark outbox event published feature")
@ExtendWith(MockitoExtension.class)
class MarkOutboxEventPublishedHandlerTest {

    @Mock
    private IOutboxEventRepository outboxEventRepository;

    @InjectMocks
    private MarkOutboxEventPublishedHandler handler;

    @Test
    void given_existing_unpublished_event_when_mark_published_then_event_is_saved_as_published() {
        OutboxEvent event = outboxEvent();
        when(outboxEventRepository.findById(event.getId())).thenReturn(Optional.of(event));

        handler.handle(new MarkOutboxEventPublishedCommand(event.getId()));

        assertThat(event.isPublished()).isTrue();
        verify(outboxEventRepository).save(event);
    }

    @Test
    void given_missing_event_when_mark_published_then_resource_not_found_is_thrown() {
        UUID id = UUID.randomUUID();
        when(outboxEventRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new MarkOutboxEventPublishedCommand(id)))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(outboxEventRepository, never()).save(any(OutboxEvent.class));
    }

    private static OutboxEvent outboxEvent() {
        return OutboxEvent.create(
                UUID.randomUUID(),
                EventType.of("ChangeCreatedEvent"),
                AggregateId.of(UUID.randomUUID()),
                Payload.of("{}"),
                OccurredOn.of(Instant.now()));
    }
}
