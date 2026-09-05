package org.dxc.changeservice.change.features.commands.assign_team_leads.application;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.exceptions.TeamLeadNotEligibleException;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.IUserAccessContextQuery;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.UserAccessContext;
import org.dxc.changeservice.shared.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@DisplayName("Assign Team Leads (bulk) feature")
@ExtendWith(MockitoExtension.class)
class AssignTeamLeadsHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @Mock
    private IUserAccessContextQuery userAccessContextQuery;

    @InjectMocks
    private AssignTeamLeadsHandler handler;

    @Test
    void given_team_review_change_when_assigning_team_leads_in_bulk_then_all_are_assigned_and_saved() {
        Action action = action("Review bulk");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        eligibleTeamLead(TEAM_LEAD_ID);
        eligibleTeamLead(OTHER_TEAM_LEAD_ID);

        handler.handle(new AssignTeamLeadsCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), List.of(TEAM_LEAD_ID, OTHER_TEAM_LEAD_ID)));

        assertThat(action.getStatus()).isEqualTo(ActionStatus.IN_REVIEW);
        assertThat(action.getTeamLeadAssignments()).hasSize(2);
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_empty_team_leads_list_when_assigned_then_invalid_value_object_exception_is_thrown() {
        assertThatThrownBy(() -> handler.handle(new AssignTeamLeadsCommand(
                UUID.randomUUID(), CHANGE_LEAD_ID, UUID.randomUUID(), List.of())))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessageContaining("Team lead IDs must not be null or empty");
    }

    @Test
    void given_change_not_found_when_assigned_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new AssignTeamLeadsCommand(
                changeId, CHANGE_LEAD_ID, UUID.randomUUID(), List.of(TEAM_LEAD_ID))))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void given_change_owned_by_another_lead_when_assigned_then_forbidden_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new AssignTeamLeadsCommand(
                change.getId(), OTHER_CHANGE_LEAD_ID, action.getId(), List.of(TEAM_LEAD_ID))))
                .isInstanceOf(ForbiddenResourceAccessException.class);
    }

    @Test
    void given_ineligible_team_lead_when_assigned_then_not_eligible_exception_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userAccessContextQuery.findAccessContextByUserId(TEAM_LEAD_ID)).thenReturn(Optional.of(
                new UserAccessContext(TEAM_LEAD_ID, true, Set.of("DEVELOPER"))));

        assertThatThrownBy(() -> handler.handle(new AssignTeamLeadsCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), List.of(TEAM_LEAD_ID))))
                .isInstanceOf(TeamLeadNotEligibleException.class);
    }

    private void eligibleTeamLead(String teamLeadId) {
        when(userAccessContextQuery.findAccessContextByUserId(teamLeadId)).thenReturn(Optional.of(
                new UserAccessContext(teamLeadId, true, Set.of("TEAM_LEAD"))));
    }
}
