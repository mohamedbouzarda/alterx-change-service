package org.dxc.changeservice.seedwork.adapter.in.web.validation.validators;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

@DisplayName("MultipartFileValidator web validator")
class MultipartFileValidatorTest {

    private final MultipartFileValidator validator = new MultipartFileValidator();

    @Test
    void given_valid_file_when_validated_then_true_is_returned() {
        MockMultipartFile file = new MockMultipartFile("file", "plan.PDF", "application/pdf", "abc".getBytes());

        boolean valid = validator.isValid(file, context());

        assertThat(valid).isTrue();
    }

    @ParameterizedTest
    @MethodSource("invalidFiles")
    void given_invalid_file_when_validated_then_false_is_returned(MultipartFile file) {
        boolean valid = validator.isValid(file, context());

        assertThat(valid).isFalse();
    }

    private static Stream<MultipartFile> invalidFiles() {
        return Stream.of(
                null,
                new MockMultipartFile("file", "plan.pdf", "application/pdf", new byte[0]),
                new MockMultipartFile("file", null, "application/pdf", "abc".getBytes()),
                new MockMultipartFile("file", " ", "application/pdf", "abc".getBytes()),
                new MockMultipartFile("file", "plan", "application/octet-stream", "abc".getBytes()),
                new MockMultipartFile("file", "plan.", "application/octet-stream", "abc".getBytes()),
                new MockMultipartFile("file", "script.exe", "application/octet-stream", "abc".getBytes())
        );
    }

    private static ConstraintValidatorContext context() {
        return mock(ConstraintValidatorContext.class, RETURNS_DEEP_STUBS);
    }
}
