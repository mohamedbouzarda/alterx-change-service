package org.dxc.changeservice.change.features.commands.add_actions.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;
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
import static org.dxc.changeservice.change.features.FeatureTestFixtures.CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.OTHER_CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.draftChange;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Add actions feature")
@ExtendWith(MockitoExtension.class)
class AddActionsHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @InjectMocks
    private AddActionsHandler handler;

    @Test
    void given_existing_change_owned_by_change_lead_when_add_actions_then_all_actions_are_added() {
        Change change = draftChange();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        List<UUID> actionIds = handler.handle(new AddActionsCommand(change.getId(), CHANGE_LEAD_ID, List.of(
                new AddActionsCommand.ActionCommand("Action one", "Description one", "Rollback one"),
                new AddActionsCommand.ActionCommand("Action two", "Description two", "Rollback two"))));

        assertThat(actionIds).hasSize(2);
        assertThat(change.getActions()).hasSize(2);
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_change_owned_by_another_lead_when_add_actions_then_forbidden_is_thrown() {
        Change change = draftChange();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new AddActionsCommand(change.getId(), OTHER_CHANGE_LEAD_ID, List.of(
                new AddActionsCommand.ActionCommand("Action one", "Description one", "Rollback one")))))
                .isInstanceOf(ForbiddenResourceAccessException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_missing_change_when_add_actions_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new AddActionsCommand(changeId, CHANGE_LEAD_ID, List.of(
                new AddActionsCommand.ActionCommand("Action one", "Description one", "Rollback one")))))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }
}
