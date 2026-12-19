package org.pdfgen.pdfgeneratorbe.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.pdfgen.pdfgeneratorbe.service.PdfGenerationService;
import org.pdfgen.pdfgeneratorbe.validation.ValidTemplateName;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/pdf")
@RequiredArgsConstructor
public class PdfController {

    private static final String DEFAULT_FILE_NAME = "generated.pdf";

    private final PdfGenerationService pdfService;

    public record PdfRequest(
            @NotBlank(message = "cannot be empty")
            @ValidTemplateName
            String templateName,
            Map<String, Object> data,
            String outputFileName
    ) {}

    @PostMapping("/generate")
    public ResponseEntity<byte[]> generatePdf(@Valid @RequestBody PdfRequest request) {
        log.info("PDF generation requested for template: {}", request.templateName());

        byte[] pdfBytes = pdfService.generatePdf(request.templateName(), request.data());
        String fileName = resolveFileName(request.outputFileName());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(fileName, StandardCharsets.UTF_8)
                .build());

        log.info("PDF generated successfully: {}", fileName);
        return ResponseEntity.ok().headers(headers).body(pdfBytes);
    }

    private static String resolveFileName(String requested) {
        if (requested == null || requested.isBlank()) {
            return DEFAULT_FILE_NAME;
        }
        // Keep only the file name part, in case a path was sent
        String fileName = requested.replaceAll(".*[/\\\\]", "").trim();
        if (fileName.isEmpty()) {
            return DEFAULT_FILE_NAME;
        }
        return fileName.toLowerCase().endsWith(".pdf") ? fileName : fileName + ".pdf";
    }
}
