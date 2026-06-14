package org.dxc.changeservice.seedwork.adapter.in.web.validation.validators;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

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

    @Test
    void given_empty_file_when_validated_then_false_is_returned() {
        MockMultipartFile file = new MockMultipartFile("file", "plan.pdf", "application/pdf", new byte[0]);

        boolean valid = validator.isValid(file, context());

        assertThat(valid).isFalse();
    }

    @Test
    void given_disallowed_extension_when_validated_then_false_is_returned() {
        MockMultipartFile file = new MockMultipartFile("file", "script.exe", "application/octet-stream", "abc".getBytes());

        boolean valid = validator.isValid(file, context());

        assertThat(valid).isFalse();
    }

    private static ConstraintValidatorContext context() {
        return mock(ConstraintValidatorContext.class, RETURNS_DEEP_STUBS);
    }
}
