package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.InvoiceCreateDTO;
import org.example.dto.InvoiceDTO;
import org.example.dto.PaymentAttemptDTO;
import org.example.entity.Invoice;
import org.example.entity.PaymentAttempt;
import org.example.mapper.InvoiceMapper;
import org.example.mapper.PaymentAttemptMapper;
import org.example.service.interfaces.IInvoiceService;
import org.example.service.interfaces.IPaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/invoices")
@RequiredArgsConstructor
@Validated
public class InvoiceController {

    private final IInvoiceService invoiceService;
    private final IPaymentService paymentService;
    private final InvoiceMapper invoiceMapper;
    private final PaymentAttemptMapper paymentAttemptMapper;

    @GetMapping
    public ResponseEntity<List<InvoiceDTO>> list() {
        List<InvoiceDTO> dtos = invoiceService.list().stream()
                .map(invoiceMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvoiceDTO> getById(@PathVariable Long id) {
        Invoice invoice = invoiceService.getById(id);
        return ResponseEntity.ok(invoiceMapper.toDTOWithLines(invoice));
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<PaymentAttemptDTO> pay(
            @PathVariable Long id,
            @RequestBody @Valid InvoiceCreateDTO request
    ) {
        PaymentAttempt attempt = paymentService.payInvoice(
                id,
                request.amount(),
                request.provider(),
                request.payload()
        );

        return ResponseEntity.ok(paymentAttemptMapper.toDTO(attempt));
    }
}
