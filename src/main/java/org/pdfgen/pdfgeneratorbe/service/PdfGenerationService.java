package org.pdfgen.pdfgeneratorbe.service;

import jakarta.validation.constraints.NotBlank;
import org.pdfgen.pdfgeneratorbe.exception.PdfGenerationException;
import org.pdfgen.pdfgeneratorbe.exception.TemplateNotFoundException;
import org.pdfgen.pdfgeneratorbe.validation.ValidTemplateName;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.ByteArrayOutputStream;
import java.util.Map;

/**
 * Renders a Thymeleaf template with the given data and converts the resulting HTML to PDF.
 * <p>
 * The template name is validated here too (method validation), so the service stays safe
 * even when it is called from somewhere other than the REST controller.
 */
@Service
@Validated
public class PdfGenerationService {

    private final TemplateEngine templateEngine;
    private final ResourceLoader resourceLoader;
    private final String templatePrefix;
    private final String templateSuffix;

    // Explicit constructor (no Lombok): @Value on constructor parameters is not copied by @RequiredArgsConstructor
    public PdfGenerationService(TemplateEngine templateEngine,
                                ResourceLoader resourceLoader,
                                @Value("${spring.thymeleaf.prefix:classpath:/templates/}") String templatePrefix,
                                @Value("${spring.thymeleaf.suffix:.html}") String templateSuffix) {
        this.templateEngine = templateEngine;
        this.resourceLoader = resourceLoader;
        this.templatePrefix = templatePrefix;
        this.templateSuffix = templateSuffix;
    }

    public byte[] generatePdf(@NotBlank @ValidTemplateName String templateName, Map<String, Object> data) {
        if (!templateExists(templateName)) {
            throw new TemplateNotFoundException(templateName);
        }

        Context context = new Context();
        if (data != null) {
            context.setVariables(data);
        }

        try {
            String htmlContent = templateEngine.process(templateName, context);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ITextRenderer renderer = new ITextRenderer();
            // Base URL = templates folder, so templates can reference images/CSS with relative paths
            // (e.g. <img src="images/logo.png"/>), both from the IDE and from the packaged jar.
            String baseUrl = resourceLoader.getResource(templatePrefix).getURL().toExternalForm();
            renderer.setDocumentFromString(htmlContent, baseUrl);
            renderer.layout();
            renderer.createPDF(outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new PdfGenerationException("Unable to generate PDF from template '" + templateName + "'", e);
        }
    }

    private boolean templateExists(String templateName) {
        return resourceLoader.getResource(templatePrefix + templateName + templateSuffix).exists();
    }
}
