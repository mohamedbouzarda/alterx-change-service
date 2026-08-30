package org.dxc.changeservice.change.features.commands.add_attachments.application;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Add attachments command")
class AddAttachmentsCommandTest {

    @Test
    void given_same_file_content_when_attachment_items_are_compared_then_array_content_is_used() {
        AddAttachmentsCommand.AttachmentItem first =
                new AddAttachmentsCommand.AttachmentItem("plan", "pdf", new byte[]{1, 2, 3});
        AddAttachmentsCommand.AttachmentItem second =
                new AddAttachmentsCommand.AttachmentItem("plan", "pdf", new byte[]{1, 2, 3});

        assertThat(first)
                .isEqualTo(second)
                .hasSameHashCodeAs(second);
        assertThat(first.equals(first)).isTrue();
        assertThat(first.equals(null)).isFalse();
        assertThat(first.equals("string")).isFalse();
    }

    @Test
    void given_mutable_file_content_when_attachment_item_is_created_then_content_is_defensively_copied() {
        byte[] content = {1, 2, 3};
        AddAttachmentsCommand.AttachmentItem item =
                new AddAttachmentsCommand.AttachmentItem("plan", "pdf", content);

        content[0] = 9;
        byte[] returnedContent = item.fileContent();
        returnedContent[1] = 9;

        assertThat(item.fileContent()).containsExactly(1, 2, 3);
    }

    @Test
    void given_mutable_attachment_list_when_command_is_created_then_list_is_defensively_copied() {
        List<AddAttachmentsCommand.AttachmentItem> attachments = new ArrayList<>();
        attachments.add(new AddAttachmentsCommand.AttachmentItem("plan", "pdf", new byte[]{1}));
        AddAttachmentsCommand command = new AddAttachmentsCommand(UUID.randomUUID(), "lead-1", attachments);

        attachments.clear();

        List<AddAttachmentsCommand.AttachmentItem> commandAttachments = command.attachments();
        assertThat(command.attachments()).hasSize(1);
        assertThatThrownBy(commandAttachments::clear)
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void given_null_attachment_list_when_command_is_created_then_null_is_preserved() {
        AddAttachmentsCommand command = new AddAttachmentsCommand(UUID.randomUUID(), "lead-1", null);

        assertThat(command.attachments()).isNull();
    }

    @Test
    void given_null_file_content_when_attachment_item_is_used_then_null_content_is_handled_consistently() {
        AddAttachmentsCommand.AttachmentItem item =
                new AddAttachmentsCommand.AttachmentItem("plan", "pdf", null);
        AddAttachmentsCommand.AttachmentItem sameItem =
                new AddAttachmentsCommand.AttachmentItem("plan", "pdf", null);
        AddAttachmentsCommand.AttachmentItem differentItem =
                new AddAttachmentsCommand.AttachmentItem("rollback", "pdf", null);

        assertThat(item.fileContent()).isNull();
        assertThat(item)
                .isEqualTo(sameItem)
                .isNotEqualTo(differentItem);
        assertThat(item.toString()).contains("fileContentLength=0");
    }

    @Test
    void given_different_file_content_when_attachment_items_are_compared_then_they_are_not_equal() {
        AddAttachmentsCommand.AttachmentItem first =
                new AddAttachmentsCommand.AttachmentItem("plan", "pdf", new byte[]{1});
        AddAttachmentsCommand.AttachmentItem second =
                new AddAttachmentsCommand.AttachmentItem("plan", "pdf", new byte[]{2});
        AddAttachmentsCommand.AttachmentItem diffName =
                new AddAttachmentsCommand.AttachmentItem("plan-2", "pdf", new byte[]{1});
        AddAttachmentsCommand.AttachmentItem diffExt =
                new AddAttachmentsCommand.AttachmentItem("plan", "png", new byte[]{1});

        assertThat(first).isNotEqualTo(second);
        assertThat(first).isNotEqualTo(diffName);
        assertThat(first).isNotEqualTo(diffExt);
        assertThat(first.toString()).contains("fileContentLength=1");
    }
}
