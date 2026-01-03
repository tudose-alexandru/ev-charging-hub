package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.InvoiceDomain;
import org.example.domain.PaymentDomain;
import org.example.entity.Invoice;
import org.example.entity.PaymentAttempt;
import org.example.entity.enums.InvoiceStatus;
import org.example.entity.enums.PaymentStatus;
import org.example.repository.InvoiceRepository;
import org.example.repository.PaymentAttemptRepository;
import org.example.service.interfaces.IPaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class PaymentService implements IPaymentService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentAttemptRepository paymentAttemptRepository;
    private final Clock clock;
    private final InvoiceDomain invoiceDomain;
    private final PaymentDomain paymentDomain;

    @Override
    @Transactional
    public PaymentAttempt payInvoice(Long invoiceId, BigDecimal amount, String provider, String payload) {
        // 1. Service Layer check: Existence
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found with id: " + invoiceId));

        // 2. Domain Layer logic: Business rules
        invoiceDomain.pay(invoice, OffsetDateTime.now(clock));

        PaymentAttempt attempt = paymentDomain.createSuccessAttempt(
                invoiceId, amount, provider, payload, OffsetDateTime.now(clock)
        );

        // 3. Persist
        attempt = paymentAttemptRepository.save(attempt);
        invoiceRepository.save(invoice);

        return attempt;
    }
}
