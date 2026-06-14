package org.dxc.changeservice.change.features.commands.remove_attachment.application;

import org.dxc.changeservice.change.domain.entities.Attachment;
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

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.OTHER_CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.attachment;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.draftChange;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Remove attachment feature")
@ExtendWith(MockitoExtension.class)
class RemoveAttachmentHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @Mock
    private IFileStorage fileStorage;

    @InjectMocks
    private RemoveAttachmentHandler handler;

    @Test
    void given_draft_change_with_attachment_when_remove_attachment_then_file_is_deleted_and_attachment_is_removed() {
        Attachment attachment = attachment("release-plan", "changes/release-plan.pdf");
        Change change = draftChange();
        change.addAttachments(attachment);
        change.clearDomainEvents();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        handler.handle(new RemoveAttachmentCommand(change.getId(), CHANGE_LEAD_ID, attachment.getId()));

        assertThat(change.getAttachments()).isEmpty();
        verify(fileStorage).delete("changes/release-plan.pdf");
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_missing_change_when_remove_attachment_then_resource_not_found_is_thrown_and_file_is_not_deleted() {
        UUID changeId = UUID.randomUUID();
        UUID attachmentId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new RemoveAttachmentCommand(changeId, CHANGE_LEAD_ID, attachmentId)))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(fileStorage, eventPublisher);
    }

    @Test
    void given_change_owned_by_another_lead_when_remove_attachment_then_forbidden_is_thrown_and_file_is_not_deleted() {
        Attachment attachment = attachment("release-plan", "changes/release-plan.pdf");
        Change change = draftChange();
        change.addAttachments(attachment);
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new RemoveAttachmentCommand(
                change.getId(), OTHER_CHANGE_LEAD_ID, attachment.getId())))
                .isInstanceOf(ForbiddenResourceAccessException.class);
        verifyNoInteractions(fileStorage, eventPublisher);
    }
}
