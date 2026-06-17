package org.dxc.changeservice.seedwork.application.ports.out;

/**
 * Contract for file storage.
 */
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
}
