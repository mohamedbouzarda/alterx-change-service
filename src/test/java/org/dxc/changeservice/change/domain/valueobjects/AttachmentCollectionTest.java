package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.entities.Attachment;
import org.dxc.changeservice.change.domain.exceptions.MaxAttachmentsExceededException;
import org.dxc.changeservice.shared.domain.exceptions.DuplicateEntityException;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;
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
        Attachment overflow = attachment("attachment-20");

        assertThatThrownBy(() -> collection.add(overflow))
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
    void given_attachment_collection_when_duplicate_attachment_is_added_then_duplicate_entity_exception_is_thrown() {
        Attachment attachment = attachment("duplicate");
        AttachmentCollection collection = AttachmentCollection.of(attachment);

        assertThatThrownBy(() -> collection.add(attachment))
                .isInstanceOf(DuplicateEntityException.class)
                .hasMessageContaining("Attachment");
    }

    @Test
    void given_bulk_add_contains_duplicate_when_added_then_collection_is_not_partially_modified() {
        Attachment existing = attachment("existing");
        Attachment valid = attachment("valid");
        AttachmentCollection collection = AttachmentCollection.of(existing);

        assertThatThrownBy(() -> collection.add(valid, existing))
                .isInstanceOf(DuplicateEntityException.class);
        assertThat(collection.toUnmodifiableList()).containsExactly(existing);
    }

    @Test
    void given_null_attachment_input_when_collection_is_created_or_changed_then_invalid_value_object_exception_is_thrown() {
        AttachmentCollection collectionForAdd = AttachmentCollection.empty();
        AttachmentCollection collectionForRemove = AttachmentCollection.empty();

        assertThatThrownBy(() -> AttachmentCollection.of((Attachment[]) null))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage("Attachment list must not be null.");

        assertThatThrownBy(() -> AttachmentCollection.of((Attachment) null))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage("Attachment must not be null.");

        assertThatThrownBy(() -> collectionForAdd.add((Attachment) null))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage("Attachment must not be null.");

        assertThatThrownBy(() -> collectionForRemove.remove((Attachment[]) null))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage("Attachment must not be null.");

        assertThatThrownBy(() -> collectionForRemove.remove((Attachment) null))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage("Attachment must not be null.");
    }

    @Test
    void given_attachment_collection_when_attachment_is_removed_then_it_is_no_longer_found() {
        Attachment attachment = attachment("release-plan");
        AttachmentCollection collection = AttachmentCollection.of(attachment);

        collection.remove(attachment);

        assertThat(collection.isEmpty()).isTrue();
        assertThat(collection.findById(attachment.getId())).isEmpty();
    }

    @Test
    void given_non_empty_attachment_collection_when_queries_are_called_then_size_list_and_lookup_are_consistent() {
        Attachment first = attachment("release-plan");
        Attachment second = attachment("rollback-plan");
        Attachment extra = attachment("extra");
        AttachmentCollection collection = AttachmentCollection.of(first);

        collection.add(second);
        var attachments = collection.toUnmodifiableList();

        assertThat(collection.isEmpty()).isFalse();
        assertThat(collection.size()).isEqualTo(2);
        assertThat(collection.findById(second.getId())).contains(second);
        assertThat(attachments).containsExactly(first, second);
        assertThatThrownBy(() -> attachments.add(extra))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
