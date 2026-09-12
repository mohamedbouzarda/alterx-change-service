package org.dxc.changeservice.change.features.commands.remove_actions.application;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.shared.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;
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
import static org.mockito.Mockito.*;

@DisplayName("Remove actions in bulk feature")
@ExtendWith(MockitoExtension.class)
class RemoveActionsHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @InjectMocks
    private RemoveActionsHandler handler;

    @Test
    void given_draft_change_with_actions_when_remove_actions_in_bulk_then_actions_are_removed() {
        Action action1 = action("Action 1");
        Action action2 = action("Action 2");
        Change change = draftChange();
        change.addActions(action1, action2);
        change.clearDomainEvents();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new RemoveActionsCommand(
                change.getId(), CHANGE_LEAD_ID, List.of(action1.getId(), action2.getId())));

        assertThat(change.getActions()).isEmpty();
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_missing_change_when_remove_actions_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new RemoveActionsCommand(
                changeId, CHANGE_LEAD_ID, List.of(UUID.randomUUID()))))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_other_change_lead_when_remove_actions_then_forbidden_is_thrown() {
        Action action = action("Action");
        Change change = draftChange();
        change.addActions(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new RemoveActionsCommand(
                change.getId(), OTHER_CHANGE_LEAD_ID, List.of(action.getId()))))
                .isInstanceOf(ForbiddenResourceAccessException.class);
        verify(changeRepository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }
}
