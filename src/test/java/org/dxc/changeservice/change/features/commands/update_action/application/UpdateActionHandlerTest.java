package org.dxc.changeservice.change.features.commands.update_action.application;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.OTHER_CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.TEAM_LEAD_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.action;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.draftChange;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.teamReviewChangeWith;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Update action feature")
@ExtendWith(MockitoExtension.class)
class UpdateActionHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @InjectMocks
    private UpdateActionHandler handler;

    @Test
    void given_editable_action_when_update_action_then_action_fields_are_updated() {
        Action action = action("Original action");
        Change change = draftChange();
        change.addActions(action);
        change.clearDomainEvents();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new UpdateActionCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), "Updated action", "Updated description", "Updated rollback"));

        assertThat(action.getTitle()).isEqualTo(Title.of("Updated action"));
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_action_with_rework_request_when_updated_then_changes_wait_for_explicit_submission() {
        Action action = action("Original action");
        Change change = teamReviewChangeWith(action);
        TeamLeadId firstLead = TeamLeadId.of(TEAM_LEAD_ID);
        TeamLeadId secondLead = TeamLeadId.of("second-team-lead");
        change.assignTeamLeadToAction(action.getId(), firstLead);
        change.assignTeamLeadToAction(action.getId(), secondLead);
        change.recordTeamLeadDecisionOnAction(
                action.getId(), firstLead, ReviewDecision.REQUEST_REWORK, "Clarify description");
        change.recordTeamLeadDecisionOnAction(
                action.getId(), secondLead, ReviewDecision.APPROVED, "Approved");
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new UpdateActionCommand(
                change.getId(), CHANGE_LEAD_ID, action.getId(), null,
                "Clarified description", null));

        assertThat(action.getStatus()).isEqualTo(ActionStatus.IN_REVIEW);
        assertThat(action.getTeamLeadAssignments()).hasSize(2);
        assertThat(action.hasUnsubmittedChanges()).isTrue();
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_missing_change_when_update_action_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new UpdateActionCommand(
                changeId, CHANGE_LEAD_ID, actionId, "Updated action", null, null)))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_change_owned_by_another_lead_when_update_action_then_forbidden_is_thrown() {
        Action action = action("Original action");
        Change change = draftChange();
        change.addActions(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new UpdateActionCommand(
                change.getId(), OTHER_CHANGE_LEAD_ID, action.getId(), "Updated action", null, null)))
                .isInstanceOf(ForbiddenResourceAccessException.class);
        verifyNoInteractions(eventPublisher);
    }
}
