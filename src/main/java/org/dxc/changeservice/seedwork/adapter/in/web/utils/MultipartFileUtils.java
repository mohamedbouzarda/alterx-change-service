package org.dxc.changeservice.seedwork.adapter.in.web.utils;

import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

/**
 * Contract for multipart file utils.
 */
public final class MultipartFileUtils {

    // Private constructor prevents anyone from instantiating this class (new MultipartFileUtils())
    private MultipartFileUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Returns the bytes or throw.
     *
     * @param file file value
     * @return bytes or throw value
     */
    public static byte[] getBytesOrThrow(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to extract bytes from uploaded file.",
                    e
            );
        }
    }
}
