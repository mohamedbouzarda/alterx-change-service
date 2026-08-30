package org.dxc.changeservice.change.features.commands.add_attachment.application;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Add attachment command")
class AddAttachmentCommandTest {

    @Test
    void given_same_file_content_when_commands_are_compared_then_array_content_is_used() {
        UUID changeId = UUID.randomUUID();
        AddAttachmentCommand first = new AddAttachmentCommand(
                changeId, "lead-1", "plan", "pdf", new byte[]{1, 2, 3});
        AddAttachmentCommand second = new AddAttachmentCommand(
                changeId, "lead-1", "plan", "pdf", new byte[]{1, 2, 3});

        assertThat(first)
                .isEqualTo(second)
                .hasSameHashCodeAs(second);
        assertThat(first.equals(first)).isTrue();
        assertThat(first.equals(null)).isFalse();
        assertThat(first.equals("string")).isFalse();
    }

    @Test
    void given_mutable_file_content_when_command_is_created_then_content_is_defensively_copied() {
        byte[] content = {1, 2, 3};
        AddAttachmentCommand command = new AddAttachmentCommand(
                UUID.randomUUID(), "lead-1", "plan", "pdf", content);

        content[0] = 9;
        byte[] returnedContent = command.fileContent();
        returnedContent[1] = 9;

        assertThat(command.fileContent()).containsExactly(1, 2, 3);
    }

    @Test
    void given_null_file_content_when_command_is_used_then_null_content_is_handled_consistently() {
        UUID changeId = UUID.randomUUID();
        AddAttachmentCommand command = new AddAttachmentCommand(
                changeId, "lead-1", "plan", "pdf", null);
        AddAttachmentCommand sameCommand = new AddAttachmentCommand(
                changeId, "lead-1", "plan", "pdf", null);
        AddAttachmentCommand differentCommand = new AddAttachmentCommand(
                changeId, "lead-1", "rollback", "pdf", null);

        assertThat(command.fileContent()).isNull();
        assertThat(command)
                .isEqualTo(sameCommand)
                .isNotEqualTo(differentCommand);
        assertThat(command.toString()).contains("fileContentLength=0");
    }

    @Test
    void given_different_file_content_when_commands_are_compared_then_they_are_not_equal() {
        UUID changeId = UUID.randomUUID();
        AddAttachmentCommand first = new AddAttachmentCommand(
                changeId, "lead-1", "plan", "pdf", new byte[]{1});
        AddAttachmentCommand second = new AddAttachmentCommand(
                changeId, "lead-1", "plan", "pdf", new byte[]{2});
        AddAttachmentCommand diffLead = new AddAttachmentCommand(
                changeId, "lead-2", "plan", "pdf", new byte[]{1});
        AddAttachmentCommand diffExt = new AddAttachmentCommand(
                changeId, "lead-1", "plan", "png", new byte[]{1});
        AddAttachmentCommand diffId = new AddAttachmentCommand(
                UUID.randomUUID(), "lead-1", "plan", "pdf", new byte[]{1});

        assertThat(first).isNotEqualTo(second);
        assertThat(first).isNotEqualTo(diffLead);
        assertThat(first).isNotEqualTo(diffExt);
        assertThat(first).isNotEqualTo(diffId);
        assertThat(first.toString()).contains("fileContentLength=1");
    }
}
