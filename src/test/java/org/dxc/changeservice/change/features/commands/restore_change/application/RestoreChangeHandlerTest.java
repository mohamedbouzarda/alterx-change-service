package org.dxc.changeservice.change.features.commands.restore_change.application;

import org.dxc.changeservice.change.features.commands.restore_change.application.port.out.IRestoreChange;
import org.dxc.changeservice.change.features.commands.restore_change.application.port.out.RestoreChangeCandidate;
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
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Restore change feature")
@ExtendWith(MockitoExtension.class)
class RestoreChangeHandlerTest {

    @Mock
    private IRestoreChange restoreChange;

    @Mock
    private IEventPublisher eventPublisher;

    @InjectMocks
    private RestoreChangeHandler handler;

    @Test
    void given_restorable_change_when_restore_change_then_change_id_is_returned_and_event_is_published() {
        RestoreChangeCandidate change = candidateOwnedBy(CHANGE_LEAD_ID);
        when(restoreChange.findRestorableById(change.changeId())).thenReturn(Optional.of(change));

        UUID restoredId = handler.handle(new RestoreChangeCommand(change.changeId(), CHANGE_LEAD_ID));

        assertThat(restoredId).isEqualTo(change.changeId());
        verify(restoreChange).restoreById(change.changeId());
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_missing_change_when_restore_change_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        when(restoreChange.findRestorableById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new RestoreChangeCommand(changeId, CHANGE_LEAD_ID)))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_change_owned_by_another_lead_when_restore_change_then_forbidden_is_thrown() {
        RestoreChangeCandidate change = candidateOwnedBy(CHANGE_LEAD_ID);
        when(restoreChange.findRestorableById(change.changeId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new RestoreChangeCommand(change.changeId(), OTHER_CHANGE_LEAD_ID)))
                .isInstanceOf(ForbiddenResourceAccessException.class);
        verifyNoInteractions(eventPublisher);
    }

    private RestoreChangeCandidate candidateOwnedBy(String changeLeadId) {
        return new RestoreChangeCandidate(UUID.randomUUID(), "CHG-202605-0001", changeLeadId);
    }
}
