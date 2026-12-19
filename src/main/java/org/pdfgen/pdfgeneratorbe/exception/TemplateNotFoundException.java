package org.pdfgen.pdfgeneratorbe.exception;

public class TemplateNotFoundException extends RuntimeException {

    public TemplateNotFoundException(String templateName) {
        super("Template not found: " + templateName);
    }
}
