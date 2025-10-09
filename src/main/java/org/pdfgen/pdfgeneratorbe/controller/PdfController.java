package org.pdfgen.pdfgeneratorbe.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.pdfgen.pdfgeneratorbe.service.PdfGenerationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/pdf")
@Validated
public class PdfController {

    private static final Logger log = LoggerFactory.getLogger(PdfController.class);
    private final PdfGenerationService pdfService;

    public PdfController(PdfGenerationService pdfService) {
        this.pdfService = pdfService;
    }

    public record PdfRequest(
            @NotEmpty(message = "Template name cannot be empty")
            String templateName,
            Map<String, Object> data,
            String outputFileName
    ) {}

    @PostMapping("/generate")
    public ResponseEntity<byte[]> generatePdfFromApi(@Valid @RequestBody PdfRequest request) throws IOException {
        log.info("Request generation pdf for template: {}", request.templateName());

            byte[] pdfBytes = pdfService.generatePdf(request.templateName(), request.data());

            String fileName = (request.outputFileName() != null && !request.outputFileName().isBlank())
                    ? request.outputFileName()
                    : "generated.pdf";

            if (!fileName.toLowerCase().endsWith(".pdf")) {
                fileName += ".pdf";
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", fileName);

            log.info("PDF generated with success: {}", fileName);
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);


    }
}