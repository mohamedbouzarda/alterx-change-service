package org.dxc.changeservice.change.features.commands.add_attachment.application;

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
import static org.dxc.changeservice.change.features.FeatureTestFixtures.draftChange;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Add attachment feature")
@ExtendWith(MockitoExtension.class)
class AddAttachmentHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IEventPublisher eventPublisher;

    @Mock
    private IFileStorage fileStorage;

    @InjectMocks
    private AddAttachmentHandler handler;

    @Test
    void given_existing_change_owned_by_change_lead_when_add_attachment_then_file_is_uploaded_and_attachment_is_added() {
        Change change = draftChange();
        byte[] content = "pdf".getBytes();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(fileStorage.upload(content, "release-plan.pdf")).thenReturn("changes/release-plan.pdf");

        UUID attachmentId = handler.handle(new AddAttachmentCommand(change.getId(), CHANGE_LEAD_ID, "release-plan", "pdf", content));

        assertThat(attachmentId).isNotNull();
        assertThat(change.getAttachments()).singleElement().satisfies(attachment -> {
            assertThat(attachment.getId()).isEqualTo(attachmentId);
            assertThat(attachment.getStoragePath()).isEqualTo("changes/release-plan.pdf");
        });
        verify(changeRepository).save(change);
        verify(eventPublisher).publishAll(anyList());
    }

    @Test
    void given_change_owned_by_another_lead_when_add_attachment_then_file_is_not_uploaded() {
        Change change = draftChange();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));

        assertThatThrownBy(() -> handler.handle(new AddAttachmentCommand(
                change.getId(), OTHER_CHANGE_LEAD_ID, "release-plan", "pdf", new byte[]{1})))
                .isInstanceOf(ForbiddenResourceAccessException.class);
        verifyNoInteractions(fileStorage, eventPublisher);
    }

    @Test
    void given_missing_change_when_add_attachment_then_resource_not_found_is_thrown_and_file_is_not_uploaded() {
        UUID changeId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new AddAttachmentCommand(
                changeId, CHANGE_LEAD_ID, "release-plan", "pdf", new byte[]{1})))
                .isInstanceOf(ResourceNotFoundException.class);
        verifyNoInteractions(fileStorage, eventPublisher);
    }
}
