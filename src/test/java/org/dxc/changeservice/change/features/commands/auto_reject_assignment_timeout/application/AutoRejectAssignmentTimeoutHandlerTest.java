package org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.application;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.events.TeamLeadAssignmentAutoRejectedEvent;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.application.port.out.IFindExpiredAssignments;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;
import org.dxc.changeservice.seedwork.domain.events.IDomainEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.TEAM_LEAD_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.action;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.teamReviewChangeWith;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Auto-reject assignment timeout feature")
@ExtendWith(MockitoExtension.class)
class AutoRejectAssignmentTimeoutHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @Mock
    private IFindExpiredAssignments findExpiredAssignments;

    @InjectMocks
    private AutoRejectAssignmentTimeoutHandler handler;

    @Test
    void given_no_expired_assignments_when_handler_runs_then_no_change_is_saved() {
        when(findExpiredAssignments.findExpiredAssignments(org.mockito.ArgumentMatchers.any(Instant.class))).thenReturn(List.of());

        handler.handle(null);

        verifyNoInteractions(changeRepository, eventPublisher);
    }

    @Test
    @SuppressWarnings("unchecked")
    void given_expired_assignment_when_handler_runs_then_assignment_is_auto_rejected() {
        Action action = action("Expired action");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadToAction(action.getId(), TeamLeadId.of(TEAM_LEAD_ID));
        change.clearDomainEvents();
        when(findExpiredAssignments.findExpiredAssignments(org.mockito.ArgumentMatchers.any(Instant.class)))
                .thenReturn(List.of(new ExpiredAssignment(change.getId(), action.getId(), TEAM_LEAD_ID)));
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(null);

        assertThat(action.getStatus()).isEqualTo(ActionStatus.IN_REVIEW);
        assertThat(action.getReplacementRequiredCount()).isEqualTo(1);
        verify(changeRepository).save(change);
        ArgumentCaptor<List<IDomainEvent>> eventsCaptor = ArgumentCaptor.forClass(List.class);
        verify(eventPublisher).publishAll(eventsCaptor.capture());
        assertThat(eventsCaptor.getValue())
                .filteredOn(TeamLeadAssignmentAutoRejectedEvent.class::isInstance)
                .singleElement()
                .satisfies(event -> {
                    TeamLeadAssignmentAutoRejectedEvent autoRejectedEvent = (TeamLeadAssignmentAutoRejectedEvent) event;
                    assertThat(autoRejectedEvent.getActionId()).isEqualTo(action.getId());
                    assertThat(autoRejectedEvent.getTeamLeadId()).isEqualTo(TeamLeadId.of(TEAM_LEAD_ID));
                    assertThat(autoRejectedEvent.getReason()).contains("48-hour review timeout");
                });
        ArgumentCaptor<Instant> cutoffCaptor = ArgumentCaptor.forClass(Instant.class);
        verify(findExpiredAssignments).findExpiredAssignments(cutoffCaptor.capture());
        assertThat(cutoffCaptor.getValue()).isBefore(Instant.now().minusSeconds(47 * 60 * 60));
    }

    @Test
    void given_expired_assignment_for_missing_change_when_handler_runs_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        when(findExpiredAssignments.findExpiredAssignments(org.mockito.ArgumentMatchers.any(Instant.class)))
                .thenReturn(List.of(new ExpiredAssignment(changeId, actionId, TEAM_LEAD_ID)));
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(null))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }
}
