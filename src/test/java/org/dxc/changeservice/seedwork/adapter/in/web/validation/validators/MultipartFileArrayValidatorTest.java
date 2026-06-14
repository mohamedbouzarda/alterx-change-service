package org.dxc.changeservice.seedwork.adapter.in.web.validation.validators;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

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

    @Test
    void given_empty_array_when_validated_then_false_is_returned() {
        boolean valid = validator.isValid(new MultipartFile[0], context());

        assertThat(valid).isFalse();
    }

    @Test
    void given_file_without_extension_when_validated_then_false_is_returned() {
        MultipartFile[] files = {
                new MockMultipartFile("files", "plan", "application/octet-stream", "abc".getBytes())
        };

        boolean valid = validator.isValid(files, context());

        assertThat(valid).isFalse();
    }

    private static ConstraintValidatorContext context() {
        return mock(ConstraintValidatorContext.class, RETURNS_DEEP_STUBS);
    }
}
