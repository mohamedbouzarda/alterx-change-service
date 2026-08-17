package org.dxc.changeservice.change.features.commands.assign_team_lead.application;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.exceptions.TeamLeadNotEligibleException;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.IUserAccessContextQuery;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.UserAccessContext;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.OTHER_CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.TEAM_LEAD_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.action;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.teamReviewChangeWith;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Assign Team Lead feature")
@ExtendWith(MockitoExtension.class)
class AssignTeamLeadHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @Mock
    private IUserAccessContextQuery userAccessContextQuery;

    @InjectMocks
    private AssignTeamLeadHandler handler;

    @Test
    void given_team_review_change_owned_by_change_lead_when_assign_team_lead_then_action_enters_review() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        eligibleTeamLead(TEAM_LEAD_ID);

        handler.handle(new AssignTeamLeadCommand(change.getId(), CHANGE_LEAD_ID, action.getId(), TEAM_LEAD_ID));

        assertThat(action.getStatus()).isEqualTo(ActionStatus.IN_REVIEW);
        assertThat(action.getTeamLeadAssignments()).singleElement().satisfies(assignment ->
                assertThat(assignment.getTeamLeadId().value()).isEqualTo(TEAM_LEAD_ID));
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_rejected_assignment_when_replacement_is_assigned_then_lineage_is_preserved() {
        Action action = action("Replace reviewer");
        Change change = teamReviewChangeWith(action);
        TeamLeadId rejectedTeamLeadId = TeamLeadId.of(TEAM_LEAD_ID);
        change.assignTeamLeadToAction(action.getId(), rejectedTeamLeadId);
        change.recordTeamLeadDecisionOnAction(
                action.getId(), rejectedTeamLeadId, ReviewDecision.REJECTED, "Unavailable");
        UUID rejectedAssignmentId = action.getTeamLeadAssignments().getFirst().getId();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        eligibleTeamLead("replacement-team-lead");

        handler.handle(new AssignTeamLeadCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), "replacement-team-lead",
                rejectedAssignmentId));

        assertThat(action.getTeamLeadAssignments()).hasSize(2);
        assertThat(action.getTeamLeadAssignments().get(1)).satisfies(replacement -> {
            assertThat(replacement.getTeamLeadId()).isEqualTo(TeamLeadId.of("replacement-team-lead"));
            assertThat(replacement.getPreviousAssignmentId().value()).isEqualTo(rejectedAssignmentId);
        });
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_change_owned_by_another_lead_when_assign_team_lead_then_forbidden_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new AssignTeamLeadCommand(
                change.getId(), OTHER_CHANGE_LEAD_ID, action.getId(), TEAM_LEAD_ID)))
                .isInstanceOf(ForbiddenResourceAccessException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_missing_change_when_assign_team_lead_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new AssignTeamLeadCommand(
                changeId, CHANGE_LEAD_ID, actionId, TEAM_LEAD_ID)))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_missing_user_when_assign_team_lead_then_resource_not_found_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new AssignTeamLeadCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), TEAM_LEAD_ID)))
                .isInstanceOf(ResourceNotFoundException.class);

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_inactive_user_when_assign_team_lead_then_team_lead_not_eligible_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID))
                .thenReturn(Optional.of(new UserAccessContext(TEAM_LEAD_ID, false, Set.of("TEAM_LEAD"))));

        assertThatThrownBy(() -> handler.handle(new AssignTeamLeadCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), TEAM_LEAD_ID)))
                .isInstanceOf(TeamLeadNotEligibleException.class);

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_user_without_team_lead_role_when_assign_team_lead_then_team_lead_not_eligible_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID))
                .thenReturn(Optional.of(new UserAccessContext(TEAM_LEAD_ID, true, Set.of("CHANGE_LEAD"))));

        assertThatThrownBy(() -> handler.handle(new AssignTeamLeadCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), TEAM_LEAD_ID)))
                .isInstanceOf(TeamLeadNotEligibleException.class);

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_access_context_for_another_user_when_assign_team_lead_then_team_lead_not_eligible_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID))
                .thenReturn(Optional.of(new UserAccessContext("another-user", true, Set.of("TEAM_LEAD"))));

        assertThatThrownBy(() -> handler.handle(new AssignTeamLeadCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), TEAM_LEAD_ID)))
                .isInstanceOf(TeamLeadNotEligibleException.class);

        verifyNoInteractions(eventPublisher);
    }

    private void eligibleTeamLead(String userId) {
        when(userAccessContextQuery.findAccessContextByUserId(userId))
                .thenReturn(Optional.of(new UserAccessContext(userId, true, Set.of("TEAM_LEAD"))));
    }
}
