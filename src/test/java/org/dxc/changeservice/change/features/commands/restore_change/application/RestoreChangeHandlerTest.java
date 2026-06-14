package org.dxc.changeservice.change.features.commands.restore_change.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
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
import static org.dxc.changeservice.change.features.FeatureTestFixtures.draftChange;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Restore change feature")
@ExtendWith(MockitoExtension.class)
class RestoreChangeHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @InjectMocks
    private RestoreChangeHandler handler;

    @Test
    void given_restorable_change_when_restore_change_then_change_id_is_returned_and_event_is_published() {
        Change change = draftChange();
        change.cancel(org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId.of(CHANGE_LEAD_ID));
        change.clearDomainEvents();
        when(changeRepository.findRestorableById(change.getId())).thenReturn(Optional.of(change));

        UUID restoredId = handler.handle(new RestoreChangeCommand(change.getId(), CHANGE_LEAD_ID));

        assertThat(restoredId).isEqualTo(change.getId());
        assertThat(change.getStatus()).isEqualTo(ChangeStatus.DRAFT);
        verify(changeRepository).saveRestored(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_missing_change_when_restore_change_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        when(changeRepository.findRestorableById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new RestoreChangeCommand(changeId, CHANGE_LEAD_ID)))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_change_owned_by_another_lead_when_restore_change_then_forbidden_is_thrown() {
        Change change = draftChange();
        change.cancel(org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId.of(CHANGE_LEAD_ID));
        when(changeRepository.findRestorableById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new RestoreChangeCommand(change.getId(), OTHER_CHANGE_LEAD_ID)))
                .isInstanceOf(ForbiddenResourceAccessException.class);
        verifyNoInteractions(eventPublisher);
    }
}
