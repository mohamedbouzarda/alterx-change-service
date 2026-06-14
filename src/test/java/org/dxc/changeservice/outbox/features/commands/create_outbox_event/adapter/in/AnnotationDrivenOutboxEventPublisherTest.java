package org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.domain.events.ChangeCreatedEvent;
import org.dxc.changeservice.change.domain.events.ChangeDeletedEvent;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.application.CreateOutboxEventCommand;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.application.port.in.ICreateOutboxEventHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@DisplayName("AnnotationDrivenOutboxEventPublisher messaging adapter")
class AnnotationDrivenOutboxEventPublisherTest {

    @Test
    void given_mapped_domain_event_when_published_then_integration_event_is_written_to_outbox() {
        ICreateOutboxEventHandler handler = mock(ICreateOutboxEventHandler.class);
        AnnotationDrivenOutboxEventPublisher publisher = new AnnotationDrivenOutboxEventPublisher(
                handler,
                objectMapper(),
                "org.dxc.changeservice.change.features.commands.create_change.adapter.out.messaging.producer"
        );
        UUID changeId = UUID.randomUUID();
        Instant occurredOn = Instant.parse("2026-05-25T08:00:00Z");
        ChangeCreatedEvent event = new ChangeCreatedEvent(
                changeId,
                ChangeKey.of("CHG-202605-0001"),
                Title.of("Replace payment gateway"),
                ChangeLeadId.of("change-lead-1"),
                RiskLevel.HIGH,
                12,
                Probability.POSSIBLE,
                ImpactLevel.MAJOR,
                occurredOn
        );

        publisher.publishAll(List.of(event));

        ArgumentCaptor<CreateOutboxEventCommand> captor =
                ArgumentCaptor.forClass(CreateOutboxEventCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(event.getEventId());
        assertThat(captor.getValue().eventType()).isEqualTo("CHANGE_CREATED");
        assertThat(captor.getValue().aggregateId()).isEqualTo(changeId);
        assertThat(captor.getValue().occurredOn()).isEqualTo(occurredOn);
        assertThat(captor.getValue().payload()).contains("\"changeKey\":\"CHG-202605-0001\"");
        assertThat(captor.getValue().payload()).contains("\"changeLeadId\":\"change-lead-1\"");
    }

    @Test
    void given_unmapped_domain_event_when_published_then_event_is_skipped() {
        ICreateOutboxEventHandler handler = mock(ICreateOutboxEventHandler.class);
        AnnotationDrivenOutboxEventPublisher publisher = new AnnotationDrivenOutboxEventPublisher(
                handler,
                objectMapper(),
                "org.dxc.changeservice.change.features.commands.create_change.adapter.out.messaging.producer"
        );

        publisher.publishAll(List.of(new ChangeDeletedEvent(
                UUID.randomUUID(),
                ChangeKey.of("CHG-202605-0002"),
                ChangeLeadId.of("change-lead-1"),
                Instant.parse("2026-05-25T08:00:00Z")
        )));

        verify(handler, never()).handle(org.mockito.ArgumentMatchers.any());
    }

    private static ObjectMapper objectMapper() {
        return new ObjectMapper().registerModule(new JavaTimeModule());
    }
}
