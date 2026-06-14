package org.dxc.changeservice.seedwork.application.ports.out;

/**
 * Contract for file storage.
 */
public interface IFileStorage {
    String upload(byte[] content, String filename); // returns storagePath
    void delete(String storagePath);
}
