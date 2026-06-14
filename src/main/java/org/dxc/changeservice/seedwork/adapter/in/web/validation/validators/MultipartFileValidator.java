package org.dxc.changeservice.seedwork.adapter.in.web.validation.validators;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.dxc.changeservice.seedwork.adapter.in.web.validation.annotations.ValidFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

/**
 * Contract for multipart file validator.
 */
public class MultipartFileValidator implements ConstraintValidator<ValidFile, MultipartFile> {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
            "txt", "csv", "png", "jpg", "jpeg", "gif", "zip"
    );
    /**
     * Validates the uploaded file value.
     *
     * @param file file value
     * @param context context value
     * @return result
     */

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {
        if (file == null || file.isEmpty()) {
            setCustomMessage(context, "Uploaded file must not be empty.");
            return false;
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isBlank()) {
            setCustomMessage(context, "File must have a valid filename.");
            return false;
        }

        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == originalFilename.length() - 1) {
            setCustomMessage(context, "File '" + originalFilename + "' must have an extension.");
            return false;
        }

        String extension = originalFilename.substring(dotIndex + 1).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            setCustomMessage(context, "File type '." + extension + "' is not permitted.");
            return false;
        }

        return true;
    }

    private void setCustomMessage(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
    }
}