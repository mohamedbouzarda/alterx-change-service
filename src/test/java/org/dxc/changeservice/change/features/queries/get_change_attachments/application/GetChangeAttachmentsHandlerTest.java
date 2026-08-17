package org.dxc.changeservice.change.features.queries.get_change_attachments.application;

import org.dxc.changeservice.change.features.queries.common.ports.out.IChangeExistenceQuery;
import org.dxc.changeservice.change.features.queries.get_change_attachments.application.projections.AttachmentSummaryProjection;
import org.dxc.changeservice.change.features.queries.get_change_attachments.application.port.out.IGetChangeAttachments;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Get change attachments feature")
@ExtendWith(MockitoExtension.class)
class GetChangeAttachmentsHandlerTest {

    @Mock
    private IChangeExistenceQuery changeExistenceQuery;

    @Mock
    private IGetChangeAttachments getChangeAttachments;

    @InjectMocks
    private GetChangeAttachmentsHandler handler;

    @Test
    void given_existing_change_when_attachments_are_listed_then_safe_metadata_is_returned() {
        UUID changeId = UUID.randomUUID();
        UUID attachmentId = UUID.randomUUID();
        when(changeExistenceQuery.existsById(changeId)).thenReturn(true);
        when(getChangeAttachments.findByChangeId(changeId, PageQuery.of(0, 20))).thenReturn(
                new PageResult<>(List.of(attachmentProjection(attachmentId)), 0, 20, 1, List.of()));

        var response = handler.handle(new GetChangeAttachmentsQuery(changeId, PageQuery.of(0, 20)));

        assertThat(response.totalElements()).isEqualTo(1);
        assertThat(response.content()).singleElement().satisfies(attachment -> {
            assertThat(attachment.id()).isEqualTo(attachmentId);
            assertThat(attachment.filename()).isEqualTo("release-plan.pdf");
            assertThat(attachment.name()).isEqualTo("release-plan");
            assertThat(attachment.extension()).isEqualTo("pdf");
        });
    }

    @Test
    void given_missing_change_when_attachments_are_listed_then_not_found_is_returned_without_querying_attachments() {
        UUID changeId = UUID.randomUUID();
        when(changeExistenceQuery.existsById(changeId)).thenReturn(false);

        assertThatThrownBy(() -> handler.handle(new GetChangeAttachmentsQuery(changeId, PageQuery.of(0, 20))))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(getChangeAttachments, never()).findByChangeId(any(), any());
    }

    private static AttachmentSummaryProjection attachmentProjection(UUID id) {
        return new AttachmentSummaryProjection() {
            @Override public UUID getId() { return id; }
            @Override public String getStoragePath() { return "changes/release-plan.pdf"; }
            @Override public String getName() { return "release-plan"; }
            @Override public String getExtension() { return "pdf"; }
            @Override public Instant getCreatedAt() { return Instant.parse("2026-05-25T08:00:00Z"); }
        };
    }
}
