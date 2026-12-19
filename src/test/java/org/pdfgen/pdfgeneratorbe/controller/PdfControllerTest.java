package org.pdfgen.pdfgeneratorbe.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PdfControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsPdfAsAttachment() throws Exception {
        String body = """
                {
                  "templateName": "invoice",
                  "outputFileName": "invoice-october",
                  "data": {
                    "customer": "ACME Corporation",
                    "order": { "id": "ORD-1", "date": "2025-10-09", "total": 1250.75 }
                  }
                }
                """;

        mockMvc.perform(post("/api/pdf/generate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", MediaType.APPLICATION_PDF_VALUE))
                .andExpect(header().string("Content-Disposition", containsString("attachment")))
                .andExpect(header().string("Content-Disposition", containsString("invoice-october.pdf")));
    }

    @Test
    void missingTemplateNameReturns400() throws Exception {
        mockMvc.perform(post("/api/pdf/generate").contentType(MediaType.APPLICATION_JSON).content("{\"data\":{}}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation error: 'templateName' cannot be empty"));
    }

    @Test
    void invalidTemplateNameReturns400() throws Exception {
        mockMvc.perform(post("/api/pdf/generate").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"templateName\":\"../secret\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("'templateName' must contain only letters")));
    }

    @Test
    void unknownTemplateReturns404() throws Exception {
        mockMvc.perform(post("/api/pdf/generate").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"templateName\":\"doesNotExist\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Template not found: doesNotExist"));
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mockMvc.perform(post("/api/pdf/generate").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest());
    }
}
