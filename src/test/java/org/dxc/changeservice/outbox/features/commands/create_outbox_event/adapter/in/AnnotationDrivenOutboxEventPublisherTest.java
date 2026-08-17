package org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.dxc.changeservice.change.features.commands.submit_to_outsourcing_manager.adapter.out.messaging.producer.ChangeSubmittedToReviewIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.adapter.out.messaging.producer.TeamLeadAssignmentAutoRejectedIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.cancel_change.adapter.out.messaging.producer.ChangeCancelledIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.complete_change.adapter.out.messaging.producer.ChangeCompletedIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.mark_action_as_done.adapter.out.messaging.producer.ActionCompletedIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.adapter.out.messaging.producer.ChangeScheduledIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.adapter.out.messaging.producer.ChangeApprovedForSchedulingIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.adapter.out.messaging.producer.OutsourcingManagerDecisionRecordedIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.record_team_lead_decision.adapter.out.messaging.producer.TeamLeadDecisionRecordedIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.remind_pending_team_leads.adapter.out.messaging.producer.PendingTeamLeadsReminderRequestedIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.start_change_execution.adapter.out.messaging.producer.ChangeStartedIntegrationEventMapper;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.fixture.AutomaticMappingDomainEvent;
import org.springframework.beans.factory.BeanCreationException;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.domain.events.ChangeSubmittedToReviewEvent;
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
import static org.mockito.ArgumentMatchers.any;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
                List.of(new ChangeSubmittedToReviewIntegrationEventMapper()),
                "org.dxc.changeservice.change.features.commands.submit_to_outsourcing_manager.adapter.out.messaging.producer"
        );
        UUID changeId = UUID.randomUUID();
        Instant occurredOn = Instant.parse("2026-05-25T08:00:00Z");
        ChangeSubmittedToReviewEvent event = new ChangeSubmittedToReviewEvent(
                changeId,
                ChangeKey.of("CHG-202605-0001"),
                Title.of("Replace payment gateway"),
                ChangeLeadId.of("change-lead-1"),
                RiskLevel.HIGH,
                12,
                occurredOn
        );

        publisher.publishAll(List.of(event));

        ArgumentCaptor<CreateOutboxEventCommand> captor =
                ArgumentCaptor.forClass(CreateOutboxEventCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(event.getEventId());
        assertThat(captor.getValue().eventType()).isEqualTo("CHANGE_SUBMITTED_FOR_OUTSOURCING_REVIEW");
        assertThat(captor.getValue().aggregateId()).isEqualTo(changeId);
        assertThat(captor.getValue().occurredOn()).isEqualTo(occurredOn);
        assertThat(captor.getValue().payload()).contains("\"changeId\":\"" + changeId + "\"");
        assertThat(captor.getValue().payload()).doesNotContain("changeKey", "changeLeadId", "riskLevel");
    }

    @Test
    void given_unmapped_domain_event_when_published_then_event_is_skipped() {
        ICreateOutboxEventHandler handler = mock(ICreateOutboxEventHandler.class);
        AnnotationDrivenOutboxEventPublisher publisher = new AnnotationDrivenOutboxEventPublisher(
                handler,
                objectMapper(),
                List.of(),
                "org.dxc.changeservice.change.features.commands.create_change.adapter.out.messaging.producer"
        );

        publisher.publishAll(List.of(new ChangeDeletedEvent(
                UUID.randomUUID(),
                ChangeKey.of("CHG-202605-0002"),
                ChangeLeadId.of("change-lead-1"),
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
                List.of(),
                "org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.fixture"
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
                "org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.invalidfixture"
        ))
                .isInstanceOf(BeanCreationException.class)
                .hasMessageContaining("requires explicit mapper");
    }

    @Test
    void given_declared_production_contracts_when_registered_then_all_explicit_mappers_are_type_compatible() {
        ICreateOutboxEventHandler handler = mock(ICreateOutboxEventHandler.class);

        AnnotationDrivenOutboxEventPublisher publisher = new AnnotationDrivenOutboxEventPublisher(
                handler,
                objectMapper(),
                List.of(
                        new ActionCompletedIntegrationEventMapper(),
                        new ChangeApprovedForSchedulingIntegrationEventMapper(),
                        new ChangeCancelledIntegrationEventMapper(),
                        new ChangeCompletedIntegrationEventMapper(),
                        new ChangeScheduledIntegrationEventMapper(),
                        new ChangeStartedIntegrationEventMapper(),
                        new ChangeSubmittedToReviewIntegrationEventMapper(),
                        new OutsourcingManagerDecisionRecordedIntegrationEventMapper(),
                        new PendingTeamLeadsReminderRequestedIntegrationEventMapper(),
                        new TeamLeadAssignmentAutoRejectedIntegrationEventMapper(),
                        new TeamLeadDecisionRecordedIntegrationEventMapper()
                ),
                "org.dxc.changeservice.change.features"
        );

        publisher.publishAll(List.of());
    }

    private static ObjectMapper objectMapper() {
        return new ObjectMapper().registerModule(new JavaTimeModule());
    }
}
