package com.btlwebnhom12.btl_web.controller;

import com.btlwebnhom12.btl_web.service.OrderService;
import com.btlwebnhom12.btl_web.service.PdfInvoiceService;
import com.btlwebnhom12.btl_web.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/customer/orders")
public class InvoicePdfController {

    private final UserService userService;
    private final OrderService orderService;
    private final SpringTemplateEngine templateEngine;
    private final PdfInvoiceService pdfInvoiceService;

    public InvoicePdfController(UserService userService,
                                OrderService orderService,
                                SpringTemplateEngine templateEngine,
                                PdfInvoiceService pdfInvoiceService) {
        this.userService = userService;
        this.orderService = orderService;
        this.templateEngine = templateEngine;
        this.pdfInvoiceService = pdfInvoiceService;
    }

    @GetMapping(value = "/{orderId}/invoice.pdf")
    public ResponseEntity<byte[]> exportInvoicePdf(@PathVariable Integer orderId, HttpServletRequest request) {
        var currentUser = userService.getCurrentUser();
        var order = orderService.getOrderOrThrow(orderId);

        // Basic authorization check: only owner can export (admin page later can do other logic)
        if (order.getUser() == null || order.getUser().getId() == null || !order.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(403).build();
        }

        var orderItems = orderService.getOrderItems(orderId);
        var items = orderService.toViews(orderItems);

        Context ctx = new Context();
        ctx.setVariable("order", order);
        ctx.setVariable("items", items);

        String html = templateEngine.process("customer/invoice_pdf", ctx);
        byte[] pdfBytes = pdfInvoiceService.htmlToPdf(html);

        String filename = "invoice-" + orderId + ".pdf";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment().filename(filename, StandardCharsets.UTF_8).build());

        return ResponseEntity.ok().headers(headers).body(pdfBytes);
    }
}

