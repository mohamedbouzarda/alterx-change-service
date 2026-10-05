package org.dxc.changeservice.change.features.commands.replace_team_leads.application;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.enums.TeamLeadAssignmentReason;
import org.dxc.changeservice.change.domain.events.TeamLeadAssignedToActionEvent;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.exceptions.TeamLeadNotEligibleException;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.IUserAccessContextQuery;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.UserAccessContext;
import org.dxc.changeservice.shared.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;
import org.dxc.changeservice.shared.domain.events.IDomainEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.*;
import static org.mockito.Mockito.*;

@DisplayName("Replace Team Leads feature")
@ExtendWith(MockitoExtension.class)
class ReplaceTeamLeadsHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @Mock
    private IUserAccessContextQuery userAccessContextQuery;

    @InjectMocks
    private ReplaceTeamLeadsHandler handler;

    @Test
    void given_multiple_rejected_assignments_when_replace_team_leads_then_all_slots_are_replaced_and_events_published() {
        Action action = action("Multiple reviewer replacements");
        Change change = teamReviewChangeWith(action);
        TeamLeadId rejected1 = TeamLeadId.of("rejected-1");
        TeamLeadId rejected2 = TeamLeadId.of("rejected-2");

        change.assignTeamLeadsToAction(action.getId(), rejected1, rejected2);
        change.recordTeamLeadDecisionOnAction(action.getId(), rejected1, ReviewDecision.REJECTED, "Cannot do it");
        change.recordTeamLeadDecisionOnAction(action.getId(), rejected2, ReviewDecision.REJECTED, "Too busy");

        UUID rejectedAssignment1Id = action.getTeamLeadAssignments().get(0).getId();
        UUID rejectedAssignment2Id = action.getTeamLeadAssignments().get(1).getId();
        change.clearDomainEvents();

        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        eligibleTeamLead("replacement-1");
        eligibleTeamLead("replacement-2");

        handler.handle(new ReplaceTeamLeadsCommand(
                change.getId(),
                CHANGE_LEAD_ID,
                action.getId(),
                List.of(
                        new TeamLeadReplacementCommandItem(rejectedAssignment1Id, "replacement-1"),
                        new TeamLeadReplacementCommandItem(rejectedAssignment2Id, "replacement-2")
                )));

        assertThat(action.getStatus()).isEqualTo(ActionStatus.IN_REVIEW);
        assertThat(action.getTeamLeadAssignments()).hasSize(4);
        assertThat(action.getReplacementRequiredCount()).isZero();
        assertThat(action.getPendingReviewCount()).isEqualTo(2);

        verify(changeRepository).save(change);

        ArgumentCaptor<List<IDomainEvent>> eventCaptor = ArgumentCaptor.forClass(List.class);
        verify(eventPublisher).publishAll(eventCaptor.capture());
        List<IDomainEvent> events = eventCaptor.getValue();
        assertThat(events).hasSize(2);
        assertThat(events).allMatch(e -> e instanceof TeamLeadAssignedToActionEvent
                && ((TeamLeadAssignedToActionEvent) e).getAssignmentReason() == TeamLeadAssignmentReason.REJECTED_TEAM_LEAD_REPLACEMENT);
    }

    @Test
    void given_change_owned_by_another_lead_when_replace_team_leads_then_forbidden_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadsCommand(
                change.getId(), OTHER_CHANGE_LEAD_ID, action.getId(), List.of())))
                .isInstanceOf(ForbiddenResourceAccessException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_missing_change_when_replace_team_leads_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadsCommand(
                changeId, CHANGE_LEAD_ID, actionId, List.of())))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_missing_user_when_replace_team_leads_then_resource_not_found_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadsCommand(
                change.getId(),
                CHANGE_LEAD_ID,
                action.getId(),
                List.of(new TeamLeadReplacementCommandItem(UUID.randomUUID(), TEAM_LEAD_ID)))))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_ineligible_team_lead_when_replace_team_leads_then_team_lead_not_eligible_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID))
                .thenReturn(Optional.of(new UserAccessContext(TEAM_LEAD_ID, false, Set.of("TEAM_LEAD"), OWNER_CAMPUS_ID, TEAM_LEAD_ID)));

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadsCommand(
                change.getId(),
                CHANGE_LEAD_ID,
                action.getId(),
                List.of(new TeamLeadReplacementCommandItem(UUID.randomUUID(), TEAM_LEAD_ID)))))
                .isInstanceOf(TeamLeadNotEligibleException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_team_lead_from_another_campus_when_replace_team_leads_then_team_lead_not_eligible_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID))
                .thenReturn(Optional.of(new UserAccessContext(TEAM_LEAD_ID, true, Set.of("TEAM_LEAD"), OTHER_CAMPUS_ID, TEAM_LEAD_ID)));

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadsCommand(
                change.getId(),
                CHANGE_LEAD_ID,
                action.getId(),
                List.of(new TeamLeadReplacementCommandItem(UUID.randomUUID(), TEAM_LEAD_ID)))))
                .isInstanceOf(TeamLeadNotEligibleException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_team_lead_from_the_client_campus_only_when_replace_team_leads_then_team_lead_not_eligible_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID))
                .thenReturn(Optional.of(new UserAccessContext(TEAM_LEAD_ID, true, Set.of("TEAM_LEAD"), CLIENT_CAMPUS_ID, TEAM_LEAD_ID)));

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadsCommand(
                change.getId(),
                CHANGE_LEAD_ID,
                action.getId(),
                List.of(new TeamLeadReplacementCommandItem(UUID.randomUUID(), TEAM_LEAD_ID)))))
                .isInstanceOf(TeamLeadNotEligibleException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_team_lead_with_unknown_campus_when_replace_team_leads_then_team_lead_not_eligible_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID))
                .thenReturn(Optional.of(new UserAccessContext(TEAM_LEAD_ID, true, Set.of("TEAM_LEAD"), null, TEAM_LEAD_ID)));

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadsCommand(
                change.getId(),
                CHANGE_LEAD_ID,
                action.getId(),
                List.of(new TeamLeadReplacementCommandItem(UUID.randomUUID(), TEAM_LEAD_ID)))))
                .isInstanceOf(TeamLeadNotEligibleException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_replacement_without_identity_provider_subject_when_replaced_then_not_eligible() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID)).thenReturn(Optional.of(
                new UserAccessContext(TEAM_LEAD_ID, true, Set.of("TEAM_LEAD"), OWNER_CAMPUS_ID, null)));

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadsCommand(
                change.getId(),
                CHANGE_LEAD_ID,
                action.getId(),
                List.of(new TeamLeadReplacementCommandItem(UUID.randomUUID(), TEAM_LEAD_ID)))))
                .isInstanceOf(TeamLeadNotEligibleException.class);
        verifyNoInteractions(eventPublisher);
    }

    private void eligibleTeamLead(String userId) {
        when(userAccessContextQuery.findAccessContextByUserId(userId))
                .thenReturn(Optional.of(new UserAccessContext(userId, true, Set.of("TEAM_LEAD"), OWNER_CAMPUS_ID, userId)));
    }
}
