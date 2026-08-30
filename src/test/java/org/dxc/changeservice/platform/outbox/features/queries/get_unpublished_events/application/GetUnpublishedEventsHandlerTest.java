package org.dxc.changeservice.platform.outbox.features.queries.get_unpublished_events.application;

import org.dxc.changeservice.platform.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.AggregateId;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.EventType;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.OccurredOn;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.Payload;
import org.dxc.changeservice.platform.outbox.features.queries.get_unpublished_events.application.GetUnpublishedEventsHandler;
import org.dxc.changeservice.platform.outbox.features.queries.get_unpublished_events.application.GetUnpublishedEventsQuery;
import org.dxc.changeservice.platform.outbox.features.queries.get_unpublished_events.application.port.out.IFindUnpublishedEvents;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Get unpublished outbox events feature")
@ExtendWith(MockitoExtension.class)
class GetUnpublishedEventsHandlerTest {

    @Mock
    private IFindUnpublishedEvents findUnpublishedEvents;

    @InjectMocks
    private GetUnpublishedEventsHandler handler;

    @Test
    void given_limit_when_get_unpublished_events_then_read_model_result_is_returned() {
        OutboxEvent event = OutboxEvent.create(
                UUID.randomUUID(),
                EventType.of("ChangeCreatedEvent"),
                AggregateId.of(UUID.randomUUID()),
                Payload.of("{}"),
                OccurredOn.of(Instant.now()));
        when(findUnpublishedEvents.findUnpublished(10)).thenReturn(List.of(event));

        List<OutboxEvent> result = handler.handle(new GetUnpublishedEventsQuery(10));

        assertThat(result).containsExactly(event);
        verify(findUnpublishedEvents).findUnpublished(10);
    }

    @Test
    void given_no_unpublished_events_when_get_unpublished_events_then_empty_result_is_returned() {
        when(findUnpublishedEvents.findUnpublished(50)).thenReturn(List.of());

        List<OutboxEvent> result = handler.handle(new GetUnpublishedEventsQuery(50));

        assertThat(result).isEmpty();
        verify(findUnpublishedEvents).findUnpublished(50);
    }
}
