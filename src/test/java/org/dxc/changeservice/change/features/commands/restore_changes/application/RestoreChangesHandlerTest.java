package org.dxc.changeservice.change.features.commands.restore_changes.application;

import org.dxc.changeservice.change.features.commands.restore_changes.application.port.out.IRestoreChanges;
import org.dxc.changeservice.change.features.commands.restore_changes.application.port.out.RestoreChangesCandidate;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.OTHER_CHANGE_LEAD_ID;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Restore changes feature")
@ExtendWith(MockitoExtension.class)
class RestoreChangesHandlerTest {

    @Mock
    private IRestoreChanges restoreChanges;

    @Mock
    private IEventPublisher eventPublisher;

    @InjectMocks
    private RestoreChangesHandler handler;

    @Test
    void given_restorable_changes_owned_by_the_change_lead_when_restored_then_all_ids_are_returned_and_events_are_published() {
        RestoreChangesCandidate firstChange = candidateOwnedBy(CHANGE_LEAD_ID);
        RestoreChangesCandidate secondChange = candidateOwnedBy(CHANGE_LEAD_ID);
        when(restoreChanges.findRestorablesByIds(List.of(firstChange.changeId(), secondChange.changeId())))
                .thenReturn(List.of(firstChange, secondChange));

        List<UUID> restoredIds = handler.handle(new RestoreChangesCommand(
                List.of(firstChange.changeId(), secondChange.changeId()), CHANGE_LEAD_ID));

        assertThat(restoredIds).containsExactly(firstChange.changeId(), secondChange.changeId());
        verify(restoreChanges).restoreByIds(List.of(firstChange.changeId(), secondChange.changeId()));
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_a_missing_change_when_restored_then_no_change_is_restored() {
        RestoreChangesCandidate restorableChange = candidateOwnedBy(CHANGE_LEAD_ID);
        UUID missingChangeId = UUID.randomUUID();
        when(restoreChanges.findRestorablesByIds(List.of(restorableChange.changeId(), missingChangeId)))
                .thenReturn(List.of(restorableChange));

        assertThatThrownBy(() -> handler.handle(new RestoreChangesCommand(
                List.of(restorableChange.changeId(), missingChangeId), CHANGE_LEAD_ID)))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(restoreChanges, never()).restoreByIds(anyList());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_a_change_owned_by_another_lead_when_restored_then_no_change_is_restored() {
        RestoreChangesCandidate ownChange = candidateOwnedBy(CHANGE_LEAD_ID);
        RestoreChangesCandidate otherLeadChange = candidateOwnedBy(OTHER_CHANGE_LEAD_ID);
        when(restoreChanges.findRestorablesByIds(List.of(ownChange.changeId(), otherLeadChange.changeId())))
                .thenReturn(List.of(ownChange, otherLeadChange));

        assertThatThrownBy(() -> handler.handle(new RestoreChangesCommand(
                List.of(ownChange.changeId(), otherLeadChange.changeId()), CHANGE_LEAD_ID)))
                .isInstanceOf(ForbiddenResourceAccessException.class);

        verify(restoreChanges, never()).restoreByIds(anyList());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void given_duplicate_change_ids_when_restored_then_the_change_is_restored_once() {
        RestoreChangesCandidate change = candidateOwnedBy(CHANGE_LEAD_ID);
        when(restoreChanges.findRestorablesByIds(List.of(change.changeId())))
                .thenReturn(List.of(change));

        List<UUID> restoredIds = handler.handle(new RestoreChangesCommand(
                List.of(change.changeId(), change.changeId()), CHANGE_LEAD_ID));

        assertThat(restoredIds).containsExactly(change.changeId());
        verify(restoreChanges).restoreByIds(List.of(change.changeId()));
        verify(eventPublisher).publishAll(anyList());
    }

    private RestoreChangesCandidate candidateOwnedBy(String changeLeadId) {
        return new RestoreChangesCandidate(
                UUID.randomUUID(),
                "CHG-202605-0001",
                changeLeadId);
    }
}
