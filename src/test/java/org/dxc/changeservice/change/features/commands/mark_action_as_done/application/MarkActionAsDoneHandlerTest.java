package org.dxc.changeservice.change.features.commands.mark_action_as_done.application;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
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
import static org.dxc.changeservice.change.features.FeatureTestFixtures.TEAM_LEAD_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.action;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.inProgressChangeWithApprovedAction;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Mark action as done feature")
@ExtendWith(MockitoExtension.class)
class MarkActionAsDoneHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @InjectMocks
    private MarkActionAsDoneHandler handler;

    @Test
    void given_in_progress_change_when_approved_team_lead_marks_action_done_then_action_is_done() {
        Action action = action("Done action");
        Change change = inProgressChangeWithApprovedAction(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new MarkActionAsDoneCommand(change.getId(), TEAM_LEAD_ID, action.getId()));

        assertThat(action.getStatus()).isEqualTo(ActionStatus.DONE);
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_missing_change_when_mark_action_as_done_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new MarkActionAsDoneCommand(changeId, TEAM_LEAD_ID, actionId)))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }
}
