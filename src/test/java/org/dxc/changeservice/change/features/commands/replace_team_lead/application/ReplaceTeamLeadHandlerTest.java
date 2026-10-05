package org.dxc.changeservice.change.features.commands.replace_team_lead.application;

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

@DisplayName("Replace Team Lead feature")
@ExtendWith(MockitoExtension.class)
class ReplaceTeamLeadHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @Mock
    private IUserAccessContextQuery userAccessContextQuery;

    @InjectMocks
    private ReplaceTeamLeadHandler handler;

    @Test
    void given_rejected_assignment_when_replace_team_lead_then_lineage_is_preserved_and_event_published() {
        Action action = action("Replace reviewer");
        Change change = teamReviewChangeWith(action);
        TeamLeadId rejectedTeamLeadId = TeamLeadId.of(TEAM_LEAD_ID);
        change.assignTeamLeadsToAction(action.getId(), rejectedTeamLeadId);
        change.recordTeamLeadDecisionOnAction(
                action.getId(), rejectedTeamLeadId, ReviewDecision.REJECTED, "Unavailable");
        UUID rejectedAssignmentId = action.getTeamLeadAssignments().getFirst().getId();
        change.clearDomainEvents();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        eligibleTeamLead("replacement-team-lead");

        handler.handle(new ReplaceTeamLeadCommand(
                change.getId(),
                CHANGE_LEAD_ID,
                action.getId(),
                rejectedAssignmentId,
                "replacement-team-lead"));

        assertThat(action.getStatus()).isEqualTo(ActionStatus.IN_REVIEW);
        assertThat(action.getTeamLeadAssignments()).hasSize(2);
        assertThat(action.getTeamLeadAssignments().get(1)).satisfies(replacement -> {
            assertThat(replacement.getTeamLeadId()).isEqualTo(TeamLeadId.of("replacement-team-lead"));
            assertThat(replacement.getPreviousAssignmentId().value()).isEqualTo(rejectedAssignmentId);
        });
        verify(changeRepository).save(change);

        ArgumentCaptor<List<IDomainEvent>> eventCaptor = ArgumentCaptor.forClass(List.class);
        verify(eventPublisher).publishAll(eventCaptor.capture());
        assertThat(eventCaptor.getValue()).singleElement().satisfies(event -> {
            assertThat(event).isInstanceOf(TeamLeadAssignedToActionEvent.class);
            TeamLeadAssignedToActionEvent e = (TeamLeadAssignedToActionEvent) event;
            assertThat(e.getTeamLeadId()).isEqualTo(TeamLeadId.of("replacement-team-lead"));
            assertThat(e.getPreviousAssignmentId()).isEqualTo(rejectedAssignmentId);
            assertThat(e.getAssignmentReason()).isEqualTo(TeamLeadAssignmentReason.REJECTED_TEAM_LEAD_REPLACEMENT);
        });
    }

    @Test
    void given_change_owned_by_another_lead_when_replace_team_lead_then_forbidden_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadCommand(
                change.getId(), OTHER_CHANGE_LEAD_ID, action.getId(), UUID.randomUUID(), TEAM_LEAD_ID)))
                .isInstanceOf(ForbiddenResourceAccessException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_missing_change_when_replace_team_lead_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadCommand(
                changeId, CHANGE_LEAD_ID, actionId, UUID.randomUUID(), TEAM_LEAD_ID)))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_missing_user_when_replace_team_lead_then_resource_not_found_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), UUID.randomUUID(), TEAM_LEAD_ID)))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_inactive_user_when_replace_team_lead_then_team_lead_not_eligible_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID))
                .thenReturn(Optional.of(new UserAccessContext(TEAM_LEAD_ID, false, Set.of("TEAM_LEAD"), OWNER_CAMPUS_ID, TEAM_LEAD_ID)));

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), UUID.randomUUID(), TEAM_LEAD_ID)))
                .isInstanceOf(TeamLeadNotEligibleException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_team_lead_from_another_campus_when_replace_team_lead_then_team_lead_not_eligible_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID))
                .thenReturn(Optional.of(new UserAccessContext(TEAM_LEAD_ID, true, Set.of("TEAM_LEAD"), OTHER_CAMPUS_ID, TEAM_LEAD_ID)));

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), UUID.randomUUID(), TEAM_LEAD_ID)))
                .isInstanceOf(TeamLeadNotEligibleException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_team_lead_from_the_client_campus_only_when_replace_team_lead_then_team_lead_not_eligible_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID))
                .thenReturn(Optional.of(new UserAccessContext(TEAM_LEAD_ID, true, Set.of("TEAM_LEAD"), CLIENT_CAMPUS_ID, TEAM_LEAD_ID)));

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), UUID.randomUUID(), TEAM_LEAD_ID)))
                .isInstanceOf(TeamLeadNotEligibleException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_team_lead_with_unknown_campus_when_replace_team_lead_then_team_lead_not_eligible_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID))
                .thenReturn(Optional.of(new UserAccessContext(TEAM_LEAD_ID, true, Set.of("TEAM_LEAD"), null, TEAM_LEAD_ID)));

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), UUID.randomUUID(), TEAM_LEAD_ID)))
                .isInstanceOf(TeamLeadNotEligibleException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_user_without_team_lead_role_when_replace_team_lead_then_team_lead_not_eligible_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID))
                .thenReturn(Optional.of(new UserAccessContext(TEAM_LEAD_ID, true, Set.of("CHANGE_LEAD"), OWNER_CAMPUS_ID, TEAM_LEAD_ID)));

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), UUID.randomUUID(), TEAM_LEAD_ID)))
                .isInstanceOf(TeamLeadNotEligibleException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_access_context_for_another_user_when_replace_team_lead_then_team_lead_not_eligible_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID))
                .thenReturn(Optional.of(new UserAccessContext("another-user", true, Set.of("TEAM_LEAD"), OWNER_CAMPUS_ID, "another-user")));

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), UUID.randomUUID(), TEAM_LEAD_ID)))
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

        assertThatThrownBy(() -> handler.handle(new ReplaceTeamLeadCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), UUID.randomUUID(), TEAM_LEAD_ID)))
                .isInstanceOf(TeamLeadNotEligibleException.class);
        verifyNoInteractions(eventPublisher);
    }

    private void eligibleTeamLead(String userId) {
        when(userAccessContextQuery.findAccessContextByUserId(userId))
                .thenReturn(Optional.of(new UserAccessContext(userId, true, Set.of("TEAM_LEAD"), OWNER_CAMPUS_ID, userId)));
    }
}
