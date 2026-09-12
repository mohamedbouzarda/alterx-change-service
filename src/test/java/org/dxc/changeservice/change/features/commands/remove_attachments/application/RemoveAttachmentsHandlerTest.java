package org.dxc.changeservice.change.features.commands.remove_attachments.application;

import org.dxc.changeservice.change.domain.entities.Attachment;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.AttachmentExtension;
import org.dxc.changeservice.change.domain.valueobjects.AttachmentName;
import org.dxc.changeservice.shared.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;
import org.dxc.changeservice.shared.application.ports.out.IFileStorage;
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

@DisplayName("Remove attachments in bulk feature")
@ExtendWith(MockitoExtension.class)
class RemoveAttachmentsHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @Mock
    private IFileStorage fileStorage;

    @InjectMocks
    private RemoveAttachmentsHandler handler;

    @Test
    void given_draft_change_with_attachments_when_remove_attachments_in_bulk_then_attachments_removed_and_files_deleted() {
        Attachment attachment1 = Attachment.create(
                AttachmentName.of("plan1"),
                AttachmentExtension.of("pdf"),
                "changes/plan1.pdf"
        );
        Attachment attachment2 = Attachment.create(
                AttachmentName.of("plan2"),
                AttachmentExtension.of("png"),
                "changes/plan2.png"
        );
        Change change = draftChange();
        change.addAttachments(attachment1, attachment2);
        change.clearDomainEvents();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new RemoveAttachmentsCommand(
                change.getId(), CHANGE_LEAD_ID, List.of(attachment1.getId(), attachment2.getId())));

        assertThat(change.getAttachments()).isEmpty();
        verify(changeRepository).save(change);
        verify(fileStorage).delete("changes/plan1.pdf");
        verify(fileStorage).delete("changes/plan2.png");
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_missing_change_when_remove_attachments_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new RemoveAttachmentsCommand(
                changeId, CHANGE_LEAD_ID, List.of(UUID.randomUUID()))))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(eventPublisher);
        verifyNoInteractions(fileStorage);
    }

    @Test
    void given_other_change_lead_when_remove_attachments_then_forbidden_is_thrown() {
        Attachment attachment = Attachment.create(
                AttachmentName.of("plan"),
                AttachmentExtension.of("pdf"),
                "changes/plan.pdf"
        );
        Change change = draftChange();
        change.addAttachments(attachment);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new RemoveAttachmentsCommand(
                change.getId(), OTHER_CHANGE_LEAD_ID, List.of(attachment.getId()))))
                .isInstanceOf(ForbiddenResourceAccessException.class);
        verify(changeRepository, never()).save(any());
        verifyNoInteractions(eventPublisher);
        verifyNoInteractions(fileStorage);
    }
}
