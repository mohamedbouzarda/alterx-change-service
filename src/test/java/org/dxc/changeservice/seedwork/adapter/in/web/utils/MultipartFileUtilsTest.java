package org.dxc.changeservice.seedwork.adapter.in.web.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("MultipartFileUtils web utility")
class MultipartFileUtilsTest {

    @Test
    void given_readable_file_when_bytes_are_requested_then_bytes_are_returned() {
        MockMultipartFile file = new MockMultipartFile("file", "plan.pdf", "application/pdf", "abc".getBytes());

        byte[] bytes = MultipartFileUtils.getBytesOrThrow(file);

        assertThat(bytes).isEqualTo("abc".getBytes());
    }

    @Test
    void given_unreadable_file_when_bytes_are_requested_then_internal_server_error_is_thrown() throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getBytes()).thenThrow(new IOException("disk failure"));

        assertThatThrownBy(() -> MultipartFileUtils.getBytesOrThrow(file))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR));
    }
}
