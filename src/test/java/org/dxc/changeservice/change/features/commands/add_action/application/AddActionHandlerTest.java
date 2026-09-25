package org.dxc.changeservice.change.features.commands.add_action.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.change.features.commands.add_action.application.port.out.ISequenceActionKeyGenerator;
import org.dxc.changeservice.shared.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;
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
import static org.dxc.changeservice.change.features.FeatureTestFixtures.draftChange;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Add action feature")
@ExtendWith(MockitoExtension.class)
class AddActionHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private ISequenceActionKeyGenerator keyGenerator;

    @Mock
    private IEventPublisher eventPublisher;

    @InjectMocks
    private AddActionHandler handler;

    @Test
    void given_existing_change_owned_by_change_lead_when_add_action_then_action_is_added_and_events_are_published() {
        Change change = draftChange();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(keyGenerator.nextKey(change.getKey())).thenReturn(ActionKey.of("CHG-202605-0001-ACT-01"));

        AddActionResult result = handler.handle(new AddActionCommand(
                change.getId(), CHANGE_LEAD_ID, "Prepare rollout", "Prepare rollout safely", "Rollback rollout"));

        assertThat(result).isNotNull();
        assertThat(result.actionId()).isNotNull();
        assertThat(result.actionKey()).isEqualTo("CHG-202605-0001-ACT-01");
        assertThat(change.getActions()).singleElement().satisfies(action -> {
            assertThat(action.getId()).isEqualTo(result.actionId());
            assertThat(action.getKey().value()).isEqualTo(result.actionKey());
            assertThat(action.getStatus()).isEqualTo(ActionStatus.DRAFT);
        });
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_missing_change_when_add_action_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new AddActionCommand(
                changeId, CHANGE_LEAD_ID, "Title", "Description", "Rollback")))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_change_owned_by_another_lead_when_add_action_then_forbidden_is_thrown() {
        Change change = draftChange();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new AddActionCommand(
                change.getId(), OTHER_CHANGE_LEAD_ID, "Title", "Description", "Rollback")))
                .isInstanceOf(ForbiddenResourceAccessException.class);
        verifyNoInteractions(eventPublisher);
    }
}
