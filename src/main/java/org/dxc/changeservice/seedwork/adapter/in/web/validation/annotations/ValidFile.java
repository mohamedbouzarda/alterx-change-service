package org.dxc.changeservice.seedwork.adapter.in.web.validation.annotations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import org.dxc.changeservice.seedwork.adapter.in.web.validation.validators.MultipartFileValidator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MultipartFileValidator.class) // Links to the singular logic
public @interface ValidFile {
    String message() default "Invalid file upload.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
