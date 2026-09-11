package org.dxc.changeservice.shared.application.ports.out;

public interface IFileStorage {
    /**
     * Stores file content under the supplied filename.
     *
     * @param content file bytes
     * @param filename logical filename
     * @return opaque storage path
     */
    String upload(byte[] content, String filename);

    /**
     * Deletes a previously stored object.
     *
     * @param storagePath opaque path returned by {@link #upload(byte[], String)}
     */
    void delete(String storagePath);

    /**
     * Generates a temporary signed GET URL to download an object directly from storage.
     *
     * @param storagePath opaque storage key
     * @param filename original filename for Content-Disposition header
     * @param expiry duration before URL expiration
     * @return signed download URL
     */
    String generatePresignedDownloadUrl(String storagePath, String filename, java.time.Duration expiry);
}
