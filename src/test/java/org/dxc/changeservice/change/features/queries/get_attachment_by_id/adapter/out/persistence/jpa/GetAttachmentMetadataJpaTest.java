package org.dxc.changeservice.change.features.queries.get_attachment_by_id.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.projections.AttachmentMetadataProjection;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("GetAttachmentMetadataJpa persistence adapter")
@Import(GetAttachmentMetadataJpa.class)
class GetAttachmentMetadataJpaTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private GetAttachmentMetadataJpa adapter;

    @Test
    void given_existing_attachment_when_metadata_requested_then_returns_projection() {
        UUID changeId = UUID.randomUUID();
        UUID attachmentId = UUID.randomUUID();

        insertChange(changeId, "CHG-202609-0001", "Parent change", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-09-01T08:00:00Z"));
        insertAttachment(attachmentId, changeId, "architecture", Instant.parse("2026-09-01T09:00:00Z"));

        Optional<AttachmentMetadataProjection> result = adapter.findByChangeIdAndAttachmentId(changeId, attachmentId);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(attachmentId);
        assertThat(result.get().getName()).isEqualTo("architecture");
        assertThat(result.get().getExtension()).isEqualTo("pdf");
        assertThat(result.get().getFilename()).isEqualTo("architecture.pdf");
        assertThat(result.get().getStoragePath()).isNotEmpty();
    }

    @Test
    void given_deleted_attachment_when_metadata_requested_then_returns_empty() {
        UUID changeId = UUID.randomUUID();
        UUID attachmentId = UUID.randomUUID();

        insertChange(changeId, "CHG-202609-0002", "Parent change", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-09-01T08:00:00Z"));
        insertAttachment(attachmentId, changeId, "deleted", Instant.parse("2026-09-01T09:00:00Z"));
        jdbcTemplate.update("UPDATE attachments SET is_deleted = true WHERE id = ?", attachmentId);

        Optional<AttachmentMetadataProjection> result = adapter.findByChangeIdAndAttachmentId(changeId, attachmentId);

        assertThat(result).isEmpty();
    }

    @Test
    void given_attachment_for_different_change_when_metadata_requested_then_returns_empty() {
        UUID changeId1 = UUID.randomUUID();
        UUID changeId2 = UUID.randomUUID();
        UUID attachmentId = UUID.randomUUID();

        insertChange(changeId1, "CHG-202609-0003", "Change 1", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-09-01T08:00:00Z"));
        insertChange(changeId2, "CHG-202609-0004", "Change 2", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-09-01T08:00:00Z"));
        insertAttachment(attachmentId, changeId1, "architecture", Instant.parse("2026-09-01T09:00:00Z"));

        Optional<AttachmentMetadataProjection> result = adapter.findByChangeIdAndAttachmentId(changeId2, attachmentId);

        assertThat(result).isEmpty();
    }
}
