package org.dxc.changeservice.change.features.queries.get_attachment_by_id.application;

import org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.port.out.IGetAttachmentMetadata;
import org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.projections.AttachmentMetadataProjection;
import org.dxc.changeservice.change.features.queries.shared.application.ports.out.IChangeExistence;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IFileStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("GetAttachmentByIdHandler application service")
class GetAttachmentByIdHandlerTest {

    private IChangeExistence changeExistence;
    private IGetAttachmentMetadata getAttachmentMetadata;
    private IFileStorage fileStorage;
    private GetAttachmentByIdHandler handler;

    @BeforeEach
    void setUp() {
        changeExistence = mock(IChangeExistence.class);
        getAttachmentMetadata = mock(IGetAttachmentMetadata.class);
        fileStorage = mock(IFileStorage.class);
        handler = new GetAttachmentByIdHandler(changeExistence, getAttachmentMetadata, fileStorage);
    }

    @Test
    void given_non_existent_change_when_handle_then_throws_resource_not_found_exception() {
        UUID changeId = UUID.randomUUID();
        UUID attachmentId = UUID.randomUUID();
        when(changeExistence.existsById(changeId)).thenReturn(false);

        GetAttachmentByIdQuery query = new GetAttachmentByIdQuery(changeId, attachmentId);

        assertThatThrownBy(() -> handler.handle(query))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Change with id=[ " + changeId + " ] was not found");

        verify(getAttachmentMetadata, never()).findByChangeIdAndAttachmentId(any(), any());
        verify(fileStorage, never()).generatePresignedDownloadUrl(any(), any(), any());
    }

    @Test
    void given_non_existent_attachment_when_handle_then_throws_resource_not_found_exception() {
        UUID changeId = UUID.randomUUID();
        UUID attachmentId = UUID.randomUUID();
        when(changeExistence.existsById(changeId)).thenReturn(true);
        when(getAttachmentMetadata.findByChangeIdAndAttachmentId(changeId, attachmentId))
                .thenReturn(Optional.empty());

        GetAttachmentByIdQuery query = new GetAttachmentByIdQuery(changeId, attachmentId);

        assertThatThrownBy(() -> handler.handle(query))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Attachment with id=[ " + attachmentId + " ] was not found");

        verify(fileStorage, never()).generatePresignedDownloadUrl(any(), any(), any());
    }

    @Test
    void given_valid_change_and_attachment_when_handle_then_returns_presigned_download_url() {
        UUID changeId = UUID.randomUUID();
        UUID attachmentId = UUID.randomUUID();
        String storagePath = "changes/" + changeId + "/spec.pdf";
        String expectedUrl = "https://storage.example.com/attachments/" + storagePath + "?sig=token123";

        AttachmentMetadataProjection projection = mock(AttachmentMetadataProjection.class);
        when(projection.getId()).thenReturn(attachmentId);
        when(projection.getName()).thenReturn("spec");
        when(projection.getExtension()).thenReturn("pdf");
        when(projection.getStoragePath()).thenReturn(storagePath);
        when(projection.getFilename()).thenReturn("spec.pdf");

        when(changeExistence.existsById(changeId)).thenReturn(true);
        when(getAttachmentMetadata.findByChangeIdAndAttachmentId(changeId, attachmentId))
                .thenReturn(Optional.of(projection));
        when(fileStorage.generatePresignedDownloadUrl(eq(storagePath), eq("spec.pdf"), eq(Duration.ofMinutes(15))))
                .thenReturn(expectedUrl);

        GetAttachmentByIdQuery query = new GetAttachmentByIdQuery(changeId, attachmentId);
        String actualUrl = handler.handle(query);

        assertThat(actualUrl).isEqualTo(expectedUrl);
        verify(fileStorage).generatePresignedDownloadUrl(storagePath, "spec.pdf", Duration.ofMinutes(15));
    }
}
