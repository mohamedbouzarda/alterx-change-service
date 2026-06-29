package org.dxc.changeservice.change.features.commands.submit_action_after_rework.application;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.Description;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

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

@DisplayName("Submit Action revision feature")
@ExtendWith(MockitoExtension.class)
class SubmitActionAfterReworkHandlerTest {
    @Mock private IChangeRepository changeRepository;
    @Mock private IEventPublisher eventPublisher;
    @InjectMocks private SubmitActionAfterReworkHandler handler;

    @Test
    void given_modified_rework_action_when_action_is_submitted_after_rework_then_reviewers_are_reopened() {
        Action action = action("Rework action");
        Change change = teamReviewChangeWith(action);
        TeamLeadId first = TeamLeadId.of(TEAM_LEAD_ID);
        TeamLeadId second = TeamLeadId.of("team-lead-2");
        change.assignTeamLeadToAction(action.getId(), first);
        change.assignTeamLeadToAction(action.getId(), second);
        change.recordTeamLeadDecisionOnAction(action.getId(), first,
                ReviewDecision.REQUEST_REWORK, "Clarify");
        change.recordTeamLeadDecisionOnAction(action.getId(), second,
                ReviewDecision.APPROVED, "Approved revision 1");
        change.updateActionDescription(action.getId(), Description.required("Clarified"));
        change.clearDomainEvents();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new SubmitActionAfterReworkCommand(change.getId(), CHANGE_LEAD_ID, action.getId()));

        assertThat(action.getPendingReviewCount()).isEqualTo(2);
        assertThat(action.getTeamLeadAssignments().subList(2, 4))
                .allSatisfy(assignment -> assertThat(assignment.isPending()).isTrue());
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_different_change_lead_when_action_is_submitted_after_rework_then_access_is_forbidden() {
        Action action = action("Rework action");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new SubmitActionAfterReworkCommand(
                change.getId(), OTHER_CHANGE_LEAD_ID, action.getId())))
                .isInstanceOf(ForbiddenResourceAccessException.class);
        verifyNoInteractions(eventPublisher);
    }
}
