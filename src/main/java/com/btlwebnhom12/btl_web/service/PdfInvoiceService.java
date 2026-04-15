package com.btlwebnhom12.btl_web.service;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class PdfInvoiceService {

    /**
     * Convert a full HTML document (UTF-8) into PDF bytes.
     * Keep HTML/CSS relatively simple for best rendering.
     */
    public byte[] htmlToPdf(String html) {
        String safeHtml = (html == null) ? "" : html;

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(safeHtml, null);
            builder.toStream(out);
            builder.run();
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to render PDF", e);
        }
    }
}
