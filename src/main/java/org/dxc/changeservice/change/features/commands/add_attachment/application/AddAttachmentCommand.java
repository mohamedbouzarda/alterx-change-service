package org.dxc.changeservice.change.features.commands.add_attachment.application;

import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;

/**
 * Command payload for the add attachment use case.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @param name attachment display name
 * @param extension attachment file extension
 * @param fileContent attachment binary content
 * @author SAADEN Yassin
 *
 */
public record AddAttachmentCommand(
        UUID changeId,
        String changeLeadId,
        String name,
        String extension,
        byte[] fileContent
) {
    /**
     * Validates and normalizes the record components.
     */
    public AddAttachmentCommand {
        fileContent = fileContent == null ? null : fileContent.clone();
    }
    /**
     * Returns a defensive copy of the file content.
     *
     * @return result
     */
    @Override
    public byte[] fileContent() {
        return fileContent == null ? null : fileContent.clone();
    }
    /**
     * Compares this object with another value for equality.
     *
     * @param object object value
     * @return result
     */

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof AddAttachmentCommand(
                UUID thatChangeId,
                String thatChangeLeadId,
                String thatName,
                String thatExtension,
                byte[] thatFileContent))) {
            return false;
        }
        return Objects.equals(changeId, thatChangeId)
                && Objects.equals(changeLeadId, thatChangeLeadId)
                && Objects.equals(name, thatName)
                && Objects.equals(extension, thatExtension)
                && Arrays.equals(fileContent, thatFileContent);
    }
    /**
     * Returns a hash code consistent with equality.
     *
     * @return result
     */

    @Override
    public int hashCode() {
        int result = Objects.hash(changeId, changeLeadId, name, extension);
        result = 31 * result + Arrays.hashCode(fileContent);
        return result;
    }
    /**
     * Returns a diagnostic string representation.
     *
     * @return mapped value
     */

    @Override
    public String toString() {
        return "AddAttachmentCommand[changeId=" + changeId
                + ", changeLeadId=" + changeLeadId
                + ", name=" + name
                + ", extension=" + extension
                + ", fileContentLength=" + (fileContent == null ? 0 : fileContent.length)
                + ", fileContentHash=" + Arrays.hashCode(fileContent)
                + ']';
    }
}
