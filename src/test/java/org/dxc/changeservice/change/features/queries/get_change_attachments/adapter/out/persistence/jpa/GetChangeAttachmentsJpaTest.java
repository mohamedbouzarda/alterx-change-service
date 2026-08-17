package org.dxc.changeservice.change.features.queries.get_change_attachments.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("GetChangeAttachmentsJpa persistence adapter")
@Import(GetChangeAttachmentsJpa.class)
class GetChangeAttachmentsJpaTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private GetChangeAttachmentsJpa adapter;

    @Test
    void given_attachments_for_multiple_changes_when_parent_attachments_are_requested_then_only_active_parent_attachments_are_returned_in_stable_order() {
        UUID changeId = UUID.randomUUID();
        UUID otherChangeId = UUID.randomUUID();
        UUID newestAttachmentId = UUID.randomUUID();
        UUID olderAttachmentId = UUID.randomUUID();
        UUID deletedAttachmentId = UUID.randomUUID();
        insertChange(changeId, "CHG-202605-0001", "Parent change", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));
        insertChange(otherChangeId, "CHG-202605-0002", "Other change", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));
        insertAttachment(newestAttachmentId, changeId, "newest.pdf", Instant.parse("2026-05-25T11:00:00Z"));
        insertAttachment(olderAttachmentId, changeId, "older.pdf", Instant.parse("2026-05-25T10:00:00Z"));
        insertAttachment(deletedAttachmentId, changeId, "deleted.pdf", Instant.parse("2026-05-25T12:00:00Z"));
        insertAttachment(UUID.randomUUID(), otherChangeId, "other.pdf", Instant.parse("2026-05-25T12:00:00Z"));
        jdbcTemplate.update("UPDATE attachments SET is_deleted = true WHERE id = ?", deletedAttachmentId);

        var result = adapter.findByChangeId(changeId, PageQuery.of(0, 20));

        assertThat(result.totalElements()).isEqualTo(2);
        assertThat(result.content()).extracting(attachment -> attachment.getId())
                .containsExactly(newestAttachmentId, olderAttachmentId);
    }
}
