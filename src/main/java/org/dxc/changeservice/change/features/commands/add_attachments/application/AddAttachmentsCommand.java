package org.dxc.changeservice.change.features.commands.add_attachments.application;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Command payload for the add attachments use case.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @param attachments attachment items
 *
 */
public record AddAttachmentsCommand(
        UUID changeId,
        String changeLeadId,
        List<AttachmentItem> attachments
) {
    /**
     * Validates and normalizes the record components.
     */
    public AddAttachmentsCommand {
        attachments = attachments == null ? null : List.copyOf(attachments);
    }

    /**
 * Data carrier for attachment item.
 *
 * @param name attachment display name
 * @param extension attachment file extension
 * @param fileContent attachment binary content
 */
public record AttachmentItem(
            String name,
            String extension,
            byte[] fileContent
    ) {
        public AttachmentItem {
            fileContent = fileContent == null ? null : fileContent.clone();
        }
        /**
         * Returns a defensive copy of the file content.
         *
         * @return new command instance
         */
        @Override
        public byte[] fileContent() {
            return fileContent == null ? null : fileContent.clone();
        }
        @Override
    public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (!(object instanceof AttachmentItem(
                    String thatName,
                    String thatExtension,
                    byte[] thatFileContent))) {
                return false;
            }
            return Objects.equals(name, thatName)
                    && Objects.equals(extension, thatExtension)
                    && Arrays.equals(fileContent, thatFileContent);
        }
        @Override
    public int hashCode() {
            int result = Objects.hash(name, extension);
            result = 31 * result + Arrays.hashCode(fileContent);
            return result;
        }
        @Override
    public String toString() {
            return "AttachmentItem[name=" + name
                    + ", extension=" + extension
                    + ", fileContentLength=" + (fileContent == null ? 0 : fileContent.length)
                    + ", fileContentHash=" + Arrays.hashCode(fileContent)
                    + ']';
        }
    }
}
