package org.pdfgen.pdfgeneratorbe.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The annotated value must be a simple template name: letters, digits, '_' and '-', without extension.
 * <p>
 * This keeps client input away from paths ({@code ../}), file extensions and Thymeleaf fragment
 * expressions ({@code ::}). {@code null} and blank values are considered valid: combine with
 * {@code @NotBlank} when the value is required.
 */
@Documented
@Constraint(validatedBy = TemplateNameValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTemplateName {

    String message() default "must contain only letters, digits, '_' and '-' (max 100 characters, without extension)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
