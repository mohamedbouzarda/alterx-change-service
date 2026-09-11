package org.dxc.changeservice.change.features.commands.unassign_team_leads.application;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Unassign Team Leads feature")
@ExtendWith(MockitoExtension.class)
class UnassignTeamLeadsHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @InjectMocks
    private UnassignTeamLeadsHandler handler;

    @Test
    void given_team_review_change_with_assignment_when_unassigned_then_assignment_removed_and_saved() {
        Action action = action("Action with assignment");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadsToAction(action.getId(), TeamLeadId.of(TEAM_LEAD_ID));
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new UnassignTeamLeadsCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), List.of(TEAM_LEAD_ID)));

        assertThat(action.getStatus()).isEqualTo(ActionStatus.PENDING_ASSIGNMENT);
        assertThat(action.getTeamLeadAssignments()).isEmpty();
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_empty_team_leads_list_when_unassigned_then_invalid_value_object_exception_is_thrown() {
        Action action = action("Action with assignment");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadsToAction(action.getId(), TeamLeadId.of(TEAM_LEAD_ID));
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new UnassignTeamLeadsCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), List.of())))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessageContaining("Team lead IDs must not be null or empty");
    }

    @Test
    void given_change_not_found_when_unassigned_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new UnassignTeamLeadsCommand(
                changeId, CHANGE_LEAD_ID, UUID.randomUUID(), List.of(TEAM_LEAD_ID))))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void given_change_owned_by_another_lead_when_unassigned_then_forbidden_is_thrown() {
        Action action = action("Review me");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new UnassignTeamLeadsCommand(
                change.getId(), OTHER_CHANGE_LEAD_ID, action.getId(), List.of(TEAM_LEAD_ID))))
                .isInstanceOf(ForbiddenResourceAccessException.class);
    }
}
