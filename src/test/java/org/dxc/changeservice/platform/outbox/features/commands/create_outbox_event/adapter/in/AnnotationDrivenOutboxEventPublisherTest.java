package org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.fixture.AutomaticMappingDomainEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.fixture.CustomMappingDomainEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.fixture.CustomTestOutboxEventMapper;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.fixture.UnmappedTestDomainEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.AnnotationDrivenOutboxEventPublisher;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.OutboxEventMapper;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.application.CreateOutboxEventCommand;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.application.port.in.ICreateOutboxEventHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.BeanCreationException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@DisplayName("AnnotationDrivenOutboxEventPublisher messaging adapter")
class AnnotationDrivenOutboxEventPublisherTest {

    private final List<OutboxEventMapper<?, ?>> explicitMappers = List.of(new CustomTestOutboxEventMapper());

    @Test
    void given_explicitly_mapped_domain_event_when_published_then_integration_event_is_written_to_outbox() {
        ICreateOutboxEventHandler handler = mock(ICreateOutboxEventHandler.class);
        AnnotationDrivenOutboxEventPublisher publisher = new AnnotationDrivenOutboxEventPublisher(
                handler,
                objectMapper(),
                explicitMappers,
                "org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.fixture"
        );
        UUID aggregateId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        Instant occurredOn = Instant.parse("2026-05-25T08:00:00Z");
        CustomMappingDomainEvent event = new CustomMappingDomainEvent(
                eventId,
                aggregateId,
                "raw sample value",
                occurredOn
        );

        publisher.publishAll(List.of(event));

        ArgumentCaptor<CreateOutboxEventCommand> captor =
                ArgumentCaptor.forClass(CreateOutboxEventCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(eventId);
        assertThat(captor.getValue().eventType()).isEqualTo("CUSTOM_MAPPING_TEST");
        assertThat(captor.getValue().aggregateId()).isEqualTo(aggregateId);
        assertThat(captor.getValue().occurredOn()).isEqualTo(occurredOn);
        assertThat(captor.getValue().payload())
                .contains("\"aggregateId\":\"" + aggregateId + "\"")
                .contains("\"transformedData\":\"RAW SAMPLE VALUE\"");
    }

    @Test
    void given_unmapped_domain_event_when_published_then_event_is_skipped() {
        ICreateOutboxEventHandler handler = mock(ICreateOutboxEventHandler.class);
        AnnotationDrivenOutboxEventPublisher publisher = new AnnotationDrivenOutboxEventPublisher(
                handler,
                objectMapper(),
                explicitMappers,
                "org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.fixture"
        );

        publisher.publishAll(List.of(new UnmappedTestDomainEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                Instant.parse("2026-05-25T08:00:00Z")
        )));

        verify(handler, never()).handle(any());
    }

    @Test
    void given_automatic_record_mapping_when_published_then_components_are_mapped_by_name_not_position() {
        ICreateOutboxEventHandler handler = mock(ICreateOutboxEventHandler.class);
        AnnotationDrivenOutboxEventPublisher publisher = new AnnotationDrivenOutboxEventPublisher(
                handler,
                objectMapper(),
                explicitMappers,
                "org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.fixture"
        );
        UUID changeId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        Instant occurredOn = Instant.parse("2026-05-25T08:00:00Z");

        publisher.publishAll(List.of(new AutomaticMappingDomainEvent(eventId, changeId, occurredOn)));

        ArgumentCaptor<CreateOutboxEventCommand> captor = ArgumentCaptor.forClass(CreateOutboxEventCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().eventType()).isEqualTo("AUTOMATIC_MAPPING_TEST");
        assertThat(captor.getValue().payload())
                .contains("\"changeIdentifier\":\"" + changeId + "\"")
                .contains("\"eventId\":\"" + eventId + "\"")
                .contains("\"contractVersion\":1");
    }

    @Test
    void given_automatic_mapping_with_type_conversion_when_registered_then_startup_fails_fast() {
        ICreateOutboxEventHandler handler = mock(ICreateOutboxEventHandler.class);

        assertThatThrownBy(() -> new AnnotationDrivenOutboxEventPublisher(
                handler,
                objectMapper(),
                List.of(),
                "org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.invalidfixture"
        ))
                .isInstanceOf(BeanCreationException.class)
                .hasMessageContaining("requires explicit mapper");
    }

    private static ObjectMapper objectMapper() {
        return new ObjectMapper().registerModule(new JavaTimeModule());
    }
}
