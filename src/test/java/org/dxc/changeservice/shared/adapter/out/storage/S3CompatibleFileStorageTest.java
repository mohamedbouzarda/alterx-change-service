package org.dxc.changeservice.shared.adapter.out.storage;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("S3-compatible file storage adapter")
class S3CompatibleFileStorageTest {

    @Test
    void given_pdf_file_when_uploaded_then_object_is_stored_with_detected_content_type() throws Exception {
        MinioClient minioClient = mock(MinioClient.class);
        S3CompatibleFileStorage storage = new S3CompatibleFileStorage(minioClient, "change-service-attachments");

        String objectKey = storage.upload("%PDF-1.4".getBytes(), "plan.pdf");

        assertThat(objectKey).endsWith("/plan.pdf");
        verify(minioClient).putObject(argThat(args -> hasExpectedUploadArgs(args, objectKey, "application/pdf")));
    }

    @Test
    void given_unknown_file_type_when_uploaded_then_object_is_stored_as_octet_stream() throws Exception {
        MinioClient minioClient = mock(MinioClient.class);
        S3CompatibleFileStorage storage = new S3CompatibleFileStorage(minioClient, "change-service-attachments");

        String objectKey = storage.upload(new byte[]{1, 2, 3}, "file.unknownext");

        assertThat(objectKey).endsWith("/file.unknownext");
        verify(minioClient).putObject(argThat(args -> hasExpectedUploadArgs(
                args,
                objectKey,
                "application/octet-stream"
        )));
    }

    @Test
    void given_null_or_long_filename_when_uploaded_then_upload_succeeds() throws Exception {
        MinioClient minioClient = mock(MinioClient.class);
        S3CompatibleFileStorage storage = new S3CompatibleFileStorage(minioClient, "change-service-attachments");

        String longName = "a".repeat(150) + ".pdf";
        String objectKey1 = storage.upload("%PDF-1.4".getBytes(), longName);
        String objectKey2 = storage.upload("%PDF-1.4".getBytes(), null);
        String objectKey3 = storage.upload("%PDF-1.4".getBytes(), "   ");

        assertThat(objectKey1).isNotEmpty();
        assertThat(objectKey2).isNotEmpty();
        assertThat(objectKey3).isNotEmpty();
    }

    @Test
    void given_upload_failure_when_uploaded_then_runtime_exception_is_thrown() throws Exception {
        MinioClient minioClient = mock(MinioClient.class);
        doThrow(new RuntimeException("S3 connection refused"))
                .when(minioClient).putObject(any(PutObjectArgs.class));
        S3CompatibleFileStorage storage = new S3CompatibleFileStorage(minioClient, "change-service-attachments");

        assertThatThrownBy(() -> storage.upload(new byte[]{1, 2}, "doc.pdf"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Failed to upload file to object storage: doc.pdf");
    }

    @Test
    void given_storage_path_when_deleted_then_matching_object_is_removed() throws Exception {
        MinioClient minioClient = mock(MinioClient.class);
        S3CompatibleFileStorage storage = new S3CompatibleFileStorage(minioClient, "change-service-attachments");

        storage.delete("change-1/plan.pdf");

        verify(minioClient).removeObject(argThat(args ->
                "change-service-attachments".equals(args.bucket())
                        && "change-1/plan.pdf".equals(args.object())));
    }

    @Test
    void given_object_storage_delete_failure_when_deleted_then_exception_is_swallowed() throws Exception {
        MinioClient minioClient = mock(MinioClient.class);
        S3CompatibleFileStorage storage = new S3CompatibleFileStorage(minioClient, "change-service-attachments");
        doThrow(new RuntimeException("down"))
                .when(minioClient)
                .removeObject(any(RemoveObjectArgs.class));

        storage.delete("change-1/missing.pdf");

        verify(minioClient).removeObject(any(RemoveObjectArgs.class));
    }

    private static boolean hasExpectedUploadArgs(PutObjectArgs args, String objectKey, String contentType) {
        try {
            return "change-service-attachments".equals(args.bucket())
                    && objectKey.equals(args.object())
                    && contentType.equals(args.contentType());
        } catch (Exception e) {
            return false;
        }
    }
}
