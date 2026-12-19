package org.pdfgen.pdfgeneratorbe.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Validates {@link ValidTemplateName}.
 */
public class TemplateNameValidator implements ConstraintValidator<ValidTemplateName, String> {

    private static final Pattern TEMPLATE_NAME = Pattern.compile("^[A-Za-z0-9_-]{1,100}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Missing values are reported by @NotBlank, so they are not reported twice here
        if (value == null || value.isBlank()) {
            return true;
        }
        return TEMPLATE_NAME.matcher(value).matches();
    }
}
