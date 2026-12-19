package org.pdfgen.pdfgeneratorbe.service;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.pdfgen.pdfgeneratorbe.exception.TemplateNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class PdfGenerationServiceTest {

    @Autowired
    private PdfGenerationService service;

    @Test
    void generatesInvoicePdf() {
        Map<String, Object> data = Map.of(
                "customer", "ACME Corporation",
                "order", Map.of("id", "ORD-1", "date", "2025-10-09", "total", 1250.75));

        byte[] pdf = service.generatePdf("invoice", data);

        assertIsPdf(pdf);
    }

    @Test
    void generatesSalesReportPdf() {
        Map<String, Object> data = Map.of(
                "title", "Q3 Sales",
                "period", "July - September 2025",
                "sales", List.of(
                        Map.of("product", "Laptop", "quantity", 3, "revenue", 2999.97),
                        Map.of("product", "Mouse", "quantity", 10, "revenue", 199.90)));

        byte[] pdf = service.generatePdf("salesReport", data);

        assertIsPdf(pdf);
    }

    @Test
    void missingTemplateThrowsNotFound() {
        assertThatThrownBy(() -> service.generatePdf("doesNotExist", Map.of()))
                .isInstanceOf(TemplateNotFoundException.class);
    }

    /** Method validation (@Validated) protects the service even when it is not called through the controller. */
    @ParameterizedTest
    @ValueSource(strings = {"../application", "invoice.html", "invoice :: body", "a/b", "", " "})
    void invalidTemplateNameIsRejected(String name) {
        assertThatThrownBy(() -> service.generatePdf(name, Map.of()))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void nullTemplateNameIsRejected() {
        assertThatThrownBy(() -> service.generatePdf(null, Map.of()))
                .isInstanceOf(ConstraintViolationException.class);
    }

    private static void assertIsPdf(byte[] pdf) {
        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
    }
}
