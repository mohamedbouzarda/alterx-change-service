package org.dxc.changeservice.change.domain.entities;

import org.dxc.changeservice.change.domain.valueobjects.AttachmentExtension;
import org.dxc.changeservice.change.domain.valueobjects.AttachmentName;

import java.util.UUID;

/**
 * Entity: Attachment — a file linked to a Change, stored in MinIO (infrastructure detail).
 * The domain holds only metadata; the actual blob lives in MinIO.
 *
 * @author SAADEN Yassin
 */
public final class Attachment {

    private final UUID id;
    private final AttachmentName name;       // original filename without extension
    private final AttachmentExtension extension;  // without dot, e.g. "pdf"
    private final String storagePath;// MinIO object key — set by infrastructure, opaque to domain

    private Attachment(UUID id,
                       AttachmentName name,
                       AttachmentExtension extension,
                       String storagePath) {
        this.id = id;
        this.name = name;
        this.extension = extension;
        this.storagePath = storagePath;
    }

    /**
     * Creates a new attachment metadata entity.
     *
     * @param name original filename without extension
     * @param extension filename extension without dot
     * @param storagePath opaque storage key managed by infrastructure
     * @return new attachment entity
     */
    public static Attachment create(AttachmentName name,
                                    AttachmentExtension extension,
                                    String storagePath) {
        return new Attachment(
                UUID.randomUUID(),
                name, extension,
                storagePath
        );
    }

    /**
     * Reconstitutes an attachment from persistence without changing state.
     *
     * @param id persisted attachment identifier
     * @param name original filename without extension
     * @param extension filename extension without dot
     * @param storagePath opaque storage key managed by infrastructure
     * @return reconstituted attachment entity
     */
    public static Attachment reconstitute(UUID id,
                                          AttachmentName name,
                                          AttachmentExtension extension,
                                          String storagePath) {
        return new Attachment(id,
                name,
                extension,
                storagePath
        );
    }

    /**
     * Returns the attachment identifier.
     *
     * @return attachment identifier
     */
    public UUID getId() {
        return id;
    }

    /**
     * Returns the filename without extension.
     *
     * @return attachment name
     */
    public AttachmentName getName() {
        return name;
    }

    /**
     * Returns the attachment extension.
     *
     * @return attachment extension
     */
    public AttachmentExtension getExtension() {
        return extension;
    }

    /**
     * Returns the opaque storage key.
     *
     * @return storage path
     */
    public String getStoragePath() {
        return storagePath;
    }

    /**
     * Convenience: returns the full display filename, e.g. "spec.pdf".
     *
     * @return filename with extension
     */
    public String getFilename() {
        return name + "." + extension;
    }
}
