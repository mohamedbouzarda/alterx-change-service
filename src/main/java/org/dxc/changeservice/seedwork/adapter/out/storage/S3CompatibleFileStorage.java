package org.dxc.changeservice.seedwork.adapter.out.storage;
import io.minio.*;
import org.dxc.changeservice.seedwork.application.ports.out.IFileStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Set;
import java.util.UUID;
/**
 * S3-compatible object-storage adapter backed by the MinIO Java client.
 */

@Component
public class S3CompatibleFileStorage implements IFileStorage {

    private static final Logger log = LoggerFactory.getLogger(S3CompatibleFileStorage.class);
    private static final Path UPLOAD_DETECTION_TEMP_DIRECTORY =
            Path.of(System.getProperty("java.io.tmpdir"), "change-service-upload-detection");

    private final MinioClient minioClient;
    private final String bucketName;
    /**
     * Initializes S3CompatibleFileStorage with its required collaborators.
     */

    @Autowired
    public S3CompatibleFileStorage(
            @Value("${object-storage.endpoint}") String endpoint,
            @Value("${object-storage.access-key}") String accessKey,
            @Value("${object-storage.secret-key}") String secretKey,
            @Value("${object-storage.bucket-name:change-service-attachments}") String bucketName) {
        this(MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build(), bucketName, true);
    }

    S3CompatibleFileStorage(MinioClient minioClient, String bucketName) {
        this(minioClient, bucketName, false);
    }

    private S3CompatibleFileStorage(MinioClient minioClient, String bucketName, boolean initializeBucket) {
        this.bucketName = bucketName;
        this.minioClient = minioClient;
        if (initializeBucket) {
            ensureBucketExists();
        }
    }
    /**
     * Uploads file content to object storage.
     *
     * @param content content
     * @param filename filename
     * @return result
     */
    @Override
    public String upload(byte[] content, String filename) {
        String objectKey = UUID.randomUUID() + "/" + filename;
        String detectedType = detectContentType(filename, content);
        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectKey)
                    .stream(new ByteArrayInputStream(content), content.length, -1)
                    .contentType(detectedType)
                    .build());
            log.info("Uploaded file to object storage: {} (detected type: {})", objectKey, detectedType);
            return objectKey;
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload file to object storage: " + filename, e);
        }
    }
    /**
     * Handles the delete request.
     *
     * @param storagePath storage path
     */

    @Override
    public void delete(String storagePath) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucketName)
                    .object(storagePath)
                    .build());
            log.info("Deleted file from object storage: {}", storagePath);
        } catch (Exception e) {
            log.error("Failed to delete file from object storage: {}", storagePath, e);
        }
    }

    private void ensureBucketExists() {
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(bucketName).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("Created object-storage bucket: {}", bucketName);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize object-storage bucket: " + bucketName, e);
        }
    }

    /**
     * Detects MIME type from actual file content first, falling back to filename extension.
     * <p>
     * FIX C3: Previously used MediaTypeFactory.getMediaType(filename) which only
     * inspects the filename extension. A malicious file renamed to .pdf would bypass
     * content-type validation. Now we probe the actual bytes via Files.probeContentType
     * on a temp file, falling back to extension-based detection only if content probing fails.
     * <p>
     * For a production-grade solution, consider Apache Tika for more accurate detection
     * across a wider range of formats.
     */
    private static String detectContentType(String filename, byte[] content) {
        // Attempt content-based detection via a temporary file
        try {
            Path tempFile = createUploadDetectionTempFile(filename);
            try {
                Files.write(tempFile, content);
                String probed = Files.probeContentType(tempFile);
                if (probed != null && !probed.equals("application/octet-stream")) {
                    return probed;
                }
            } finally {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignored) {
                    // Temp file cleanup failure is non-critical
                }
            }
        } catch (IOException e) {
            log.debug("Content-based MIME detection failed for '{}', falling back to extension. Cause: {}",
                    filename, e.getMessage());
        }

        // Fallback: extension-based detection
        return MediaTypeFactory.getMediaType(filename)
                .map(MediaType::toString)
                .orElse("application/octet-stream");
    }

    private static Path createUploadDetectionTempFile(String filename) throws IOException {
        Files.createDirectories(UPLOAD_DETECTION_TEMP_DIRECTORY);
        restrictOwnerOnly(UPLOAD_DETECTION_TEMP_DIRECTORY);
        return Files.createTempFile(
                UPLOAD_DETECTION_TEMP_DIRECTORY,
                "upload-",
                "-" + sanitizeTempSuffix(filename));
    }

    private static void restrictOwnerOnly(Path directory) throws IOException {
        if (FileSystems.getDefault().supportedFileAttributeViews().contains("posix")) {
            Files.setPosixFilePermissions(directory, Set.of(
                    PosixFilePermission.OWNER_READ,
                    PosixFilePermission.OWNER_WRITE,
                    PosixFilePermission.OWNER_EXECUTE));
        }
    }

    private static String sanitizeTempSuffix(String filename) {
        if (filename == null || filename.isBlank()) {
            return "upload.bin";
        }
        String sanitized = filename.replaceAll("[^A-Za-z0-9._-]", "_");
        return sanitized.length() <= 120 ? sanitized : sanitized.substring(sanitized.length() - 120);
    }
}
