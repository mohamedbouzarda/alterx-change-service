package org.dxc.changeservice.change.features.commands.add_attachments.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;
import org.dxc.changeservice.seedwork.application.ports.out.IFileStorage;
import org.junit.jupiter.api.BeforeEach;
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

@DisplayName("Add attachments feature")
@ExtendWith(MockitoExtension.class)
class AddAttachmentsHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @Mock
    private IFileStorage fileStorage;

    @InjectMocks
    private AddAttachmentsHandler handler;

    @Test
    void given_existing_change_owned_by_change_lead_when_add_attachments_then_all_files_are_uploaded_and_added() {
        Change change = draftChange();
        byte[] first = "one".getBytes();
        byte[] second = "two".getBytes();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(fileStorage.upload(first, "plan.pdf")).thenReturn("changes/plan.pdf");
        when(fileStorage.upload(second, "rollback.pdf")).thenReturn("changes/rollback.pdf");

        List<UUID> ids = handler.handle(new AddAttachmentsCommand(change.getId(), CHANGE_LEAD_ID, List.of(
                new AddAttachmentsCommand.AttachmentItem("plan", "pdf", first),
                new AddAttachmentsCommand.AttachmentItem("rollback", "pdf", second))));

        assertThat(ids).hasSize(2);
        assertThat(change.getAttachments()).hasSize(2);
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_missing_change_when_add_attachments_then_resource_not_found_is_thrown_and_files_are_not_uploaded() {
        UUID changeId = UUID.randomUUID();
        byte[] content = "one".getBytes();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new AddAttachmentsCommand(changeId, CHANGE_LEAD_ID, List.of(
                new AddAttachmentsCommand.AttachmentItem("plan", "pdf", content)))))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(fileStorage, eventPublisher);
    }

    @Test
    void given_change_owned_by_another_lead_when_add_attachments_then_forbidden_is_thrown_and_files_are_not_uploaded() {
        Change change = draftChange();
        byte[] content = "one".getBytes();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new AddAttachmentsCommand(change.getId(), OTHER_CHANGE_LEAD_ID, List.of(
                new AddAttachmentsCommand.AttachmentItem("plan", "pdf", content)))))
                .isInstanceOf(ForbiddenResourceAccessException.class);
        verifyNoInteractions(fileStorage, eventPublisher);
    }
}
