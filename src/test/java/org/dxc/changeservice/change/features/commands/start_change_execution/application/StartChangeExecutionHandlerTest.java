package org.dxc.changeservice.change.features.commands.start_change_execution.application;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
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
import static org.dxc.changeservice.change.features.FeatureTestFixtures.action;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.readyForImplementationChangeWithApprovedAction;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Start change execution feature")
@ExtendWith(MockitoExtension.class)
class StartChangeExecutionHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @InjectMocks
    private StartChangeExecutionHandler handler;

    @Test
    void given_ready_for_implementation_change_when_start_execution_then_change_and_actions_are_in_progress() {
        Action action = action("Execution action");
        Change change = readyForImplementationChangeWithApprovedAction(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new StartChangeExecutionCommand(change.getId()));

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.IN_PROGRESS);
        assertThat(action.getStatus()).isEqualTo(ActionStatus.IN_PROGRESS);
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_missing_change_when_start_execution_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new StartChangeExecutionCommand(changeId)))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }
}
