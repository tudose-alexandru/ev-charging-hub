package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.entity.Invoice;
import org.example.entity.PaymentAttempt;
import org.example.service.interfaces.IInvoiceService;
import org.example.service.interfaces.IPaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final IInvoiceService invoiceService;
    private final IPaymentService paymentService;

    @GetMapping
    public ResponseEntity<List<Invoice>> list() {
        return ResponseEntity.ok(invoiceService.list());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Invoice> getById(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.getById(id));
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<PaymentAttempt> pay(
            @PathVariable Long id,
            @RequestBody PayInvoiceRequest request
    ) {
        PaymentAttempt attempt = paymentService.payInvoice(
                id,
                request.amount(),
                request.provider(),
                request.payload()
        );

        return ResponseEntity.ok(attempt);
    }

    public record PayInvoiceRequest(
            BigDecimal amount,
            String provider,
            String payload
    ) {}
}
