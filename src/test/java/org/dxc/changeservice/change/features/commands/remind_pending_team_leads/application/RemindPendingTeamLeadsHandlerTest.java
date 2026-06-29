package org.dxc.changeservice.change.features.commands.remind_pending_team_leads.application;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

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

@DisplayName("Remind pending Team Leads feature")
@ExtendWith(MockitoExtension.class)
class RemindPendingTeamLeadsHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @InjectMocks
    private RemindPendingTeamLeadsHandler handler;

    @Test
    void given_pending_assignments_when_remind_pending_team_leads_then_reminder_event_is_published() {
        Action action = action("Reminder action");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadToAction(action.getId(), TeamLeadId.of(TEAM_LEAD_ID));
        change.clearDomainEvents();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new RemindPendingTeamLeadsCommand(change.getId(), CHANGE_LEAD_ID));

        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_missing_change_when_remind_pending_team_leads_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new RemindPendingTeamLeadsCommand(changeId, CHANGE_LEAD_ID)))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_change_owned_by_another_lead_when_remind_pending_team_leads_then_forbidden_is_thrown() {
        Action action = action("Reminder action");
        Change change = teamReviewChangeWith(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new RemindPendingTeamLeadsCommand(change.getId(), OTHER_CHANGE_LEAD_ID)))
                .isInstanceOf(ForbiddenResourceAccessException.class);
        verifyNoInteractions(eventPublisher);
    }
}
