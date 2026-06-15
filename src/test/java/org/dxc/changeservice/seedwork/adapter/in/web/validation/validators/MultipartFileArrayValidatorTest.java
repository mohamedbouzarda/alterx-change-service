package org.dxc.changeservice.seedwork.adapter.in.web.validation.validators;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

@DisplayName("MultipartFileArrayValidator web validator")
class MultipartFileArrayValidatorTest {

    private final MultipartFileArrayValidator validator = new MultipartFileArrayValidator();

    @Test
    void given_valid_files_when_validated_then_true_is_returned() {
        MultipartFile[] files = {
                new MockMultipartFile("files", "plan.pdf", "application/pdf", "abc".getBytes()),
                new MockMultipartFile("files", "diagram.png", "image/png", "abc".getBytes())
        };

        boolean valid = validator.isValid(files, context());

        assertThat(valid).isTrue();
    }

    @ParameterizedTest
    @MethodSource("invalidFileArrays")
    void given_invalid_file_array_when_validated_then_false_is_returned(MultipartFile[] files) {
        boolean valid = validator.isValid(files, context());

        assertThat(valid).isFalse();
    }

    private static Stream<Arguments> invalidFileArrays() {
        return Stream.of(
                Arguments.of((Object) null),
                Arguments.of((Object) new MultipartFile[0]),
                Arguments.of((Object) new MultipartFile[] {
                        new MockMultipartFile("files", "plan.pdf", "application/pdf", new byte[0])
                }),
                Arguments.of((Object) new MultipartFile[] {
                        new MockMultipartFile("files", null, "application/pdf", "abc".getBytes())
                }),
                Arguments.of((Object) new MultipartFile[] {
                        new MockMultipartFile("files", " ", "application/pdf", "abc".getBytes())
                }),
                Arguments.of((Object) new MultipartFile[] {
                        new MockMultipartFile("files", "plan", "application/octet-stream", "abc".getBytes())
                }),
                Arguments.of((Object) new MultipartFile[] {
                        new MockMultipartFile("files", "plan.", "application/octet-stream", "abc".getBytes())
                }),
                Arguments.of((Object) new MultipartFile[] {
                        new MockMultipartFile("files", "script.exe", "application/octet-stream", "abc".getBytes())
                })
        );
    }

    private static ConstraintValidatorContext context() {
        return mock(ConstraintValidatorContext.class, RETURNS_DEEP_STUBS);
    }
}
