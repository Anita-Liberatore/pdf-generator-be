package org.pdfgen.pdfgeneratorbe.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

/** Plain unit test: no Spring context needed. */
class TemplateNameValidatorTest {

    private final TemplateNameValidator validator = new TemplateNameValidator();

    @ParameterizedTest
    @ValueSource(strings = {"invoice", "detailedInvoice", "sales-report", "report_2025", "A1"})
    void acceptsSimpleNames(String name) {
        assertThat(validator.isValid(name, null)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "../application",      // path traversal
            "images/logo",         // sub folder
            "a\\b",                // Windows separator
            "invoice.html",        // extension
            "invoice :: body",     // Thymeleaf fragment expression
            "~{invoice}",          // Thymeleaf fragment syntax
            "${7*7}",              // expression
            "invoice ",            // whitespace
            "invoice-ñ"            // non ASCII
    })
    void rejectsUnsafeNames(String name) {
        assertThat(validator.isValid(name, null)).isFalse();
    }

    @Test
    void rejectsNamesLongerThan100Characters() {
        assertThat(validator.isValid("a".repeat(100), null)).isTrue();
        assertThat(validator.isValid("a".repeat(101), null)).isFalse();
    }

    /** Missing values are left to @NotBlank, so the same error is not reported twice. */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void leavesMissingValuesToNotBlank(String name) {
        assertThat(validator.isValid(name, null)).isTrue();
    }
}
