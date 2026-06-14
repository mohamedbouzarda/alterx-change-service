package org.dxc.changeservice.seedwork.adapter.in.web.validation.annotations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import org.dxc.changeservice.seedwork.adapter.in.web.validation.validators.MultipartFileArrayValidator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MultipartFileArrayValidator.class) // Links to the logic below
public @interface ValidFiles {
    String message() default "Invalid file upload.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
