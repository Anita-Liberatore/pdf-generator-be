package org.pdfgen.pdfgeneratorbe.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Renders the detailed invoice template with the sample request in examples/detailed-invoice.json.
 * The generated PDF is also saved to target/examples/ so it can be opened and inspected.
 */
@SpringBootTest
class DetailedInvoiceTemplateTest {

    private static final Path EXAMPLE_REQUEST = Path.of("examples", "detailed-invoice.json");
    private static final Path OUTPUT = Path.of("target", "examples", "detailed-invoice.pdf");

    @Autowired
    private PdfGenerationService service;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void rendersDetailedInvoiceWithComputedTotals() throws Exception {
        Map<String, Object> request = objectMapper.readValue(
                EXAMPLE_REQUEST.toFile(), new TypeReference<Map<String, Object>>() {});
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) request.get("data");

        byte[] pdf = service.generatePdf((String) request.get("templateName"), data);

        Files.createDirectories(OUTPUT.getParent());
        Files.write(OUTPUT, pdf);

        PdfReader reader = new PdfReader(pdf);
        try {
            String text = new PdfTextExtractor(reader).getTextFromPage(1);

            assertThat(text)
                    .contains("Nordlume S.r.l.")
                    .contains("Atelier Brera S.p.A.")
                    .contains("2025/0142")
                    // item with 10% discount: 24 x 89.50 - 10% = 1,933.20
                    .contains("1,933.20")
                    // VAT breakdown by rate
                    .contains("VAT 4%")
                    .contains("VAT 10%")
                    .contains("VAT 22%")
                    .contains("5,734.80")   // taxable amount at 22%
                    // totals
                    .contains("6,104.80")   // total taxable amount
                    .contains("1,295.66")   // total VAT
                    .contains("7,400.46")   // total due
                    .contains("Page 1 of 1");

            // the logo must be embedded as an image
            assertThat(new String(pdf, StandardCharsets.ISO_8859_1)).contains("/Image");
        } finally {
            reader.close();
        }
    }
}
