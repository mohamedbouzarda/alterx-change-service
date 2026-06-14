package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.entities.Attachment;
import org.dxc.changeservice.change.domain.exceptions.MaxAttachmentsExceededException;
import org.dxc.changeservice.seedwork.domain.exceptions.DuplicateEntityException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.domain.valueobjects.ValueObjectTestFixtures.attachment;

@DisplayName("AttachmentCollection value object")
class AttachmentCollectionTest {

    @Test
    void given_attachments_when_collection_reaches_limit_then_next_add_is_rejected() {
        AttachmentCollection collection = AttachmentCollection.empty();
        for (int index = 0; index < 20; index++) {
            collection.add(attachment("attachment-" + index));
        }

        assertThatThrownBy(() -> collection.add(attachment("attachment-20")))
                .isInstanceOf(MaxAttachmentsExceededException.class)
                .hasMessageContaining("limit is 20");
    }

    @Test
    void given_more_than_twenty_attachments_when_collection_is_created_then_max_attachments_exception_is_thrown() {
        Attachment[] attachments = new Attachment[21];
        for (int index = 0; index < attachments.length; index++) {
            attachments[index] = attachment("bulk-" + index);
        }

        assertThatThrownBy(() -> AttachmentCollection.of(attachments))
                .isInstanceOf(MaxAttachmentsExceededException.class)
                .hasMessageContaining("attempted size would be 21");
    }

    @Test
    void given_duplicate_attachment_id_when_collection_is_created_then_duplicate_entity_exception_is_thrown() {
        UUID id = UUID.randomUUID();
        Attachment first = Attachment.reconstitute(id, AttachmentName.of("spec"), AttachmentExtension.of("pdf"), "path/1");
        Attachment duplicate = Attachment.reconstitute(id, AttachmentName.of("spec-copy"), AttachmentExtension.of("pdf"), "path/2");

        assertThatThrownBy(() -> AttachmentCollection.of(first, duplicate))
                .isInstanceOf(DuplicateEntityException.class)
                .hasMessageContaining("Attachment");
    }

    @Test
    void given_attachment_collection_when_attachment_is_removed_then_it_is_no_longer_found() {
        Attachment attachment = attachment("release-plan");
        AttachmentCollection collection = AttachmentCollection.of(attachment);

        collection.remove(attachment);

        assertThat(collection.isEmpty()).isTrue();
        assertThat(collection.findById(attachment.getId())).isEmpty();
    }
}
