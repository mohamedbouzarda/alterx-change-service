package org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.application;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Change;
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
import static org.dxc.changeservice.change.features.FeatureTestFixtures.awaitingSchedulingChangeWithApprovedAction;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Mark change as scheduled feature")
@ExtendWith(MockitoExtension.class)
class MarkChangeAsScheduledHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @InjectMocks
    private MarkChangeAsScheduledHandler handler;

    @Test
    void given_awaiting_scheduling_change_when_marked_scheduled_then_change_is_ready_for_implementation() {
        Action action = action("Scheduled action");
        Change change = awaitingSchedulingChangeWithApprovedAction(action);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new MarkChangeAsScheduledCommand(change.getId(), "schedule-42"));

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.READY_FOR_IMPLEMENTATION);
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_missing_change_when_mark_change_as_scheduled_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new MarkChangeAsScheduledCommand(changeId, "schedule-42")))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }
}
