package org.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.InvoiceDomain;
import org.example.domain.PaymentDomain;
import org.example.entity.Invoice;
import org.example.entity.PaymentAttempt;
import org.example.repository.InvoiceRepository;
import org.example.repository.PaymentAttemptRepository;
import org.example.service.interfaces.IPaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.OffsetDateTime;

/**
 * Implementation of {@link IPaymentService}.
 * Processes payments for invoices by coordinating between the repository and domain services.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService implements IPaymentService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentAttemptRepository paymentAttemptRepository;
    private final Clock clock;
    private final InvoiceDomain invoiceDomain;
    private final PaymentDomain paymentDomain;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public PaymentAttempt payInvoice(Long invoiceId, BigDecimal amount, String provider, String payload) {
        log.info("Processing payment for invoice ID: {}, provider: {}, amount: {}", invoiceId, provider, amount);
        // 1. Service Layer check: Existence
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> {
                    log.error("Invoice not found with id: {}", invoiceId);
                    return new IllegalArgumentException("Invoice not found with id: " + invoiceId);
                });

        // 2. Domain Layer logic: Business rules
        invoiceDomain.pay(invoice, OffsetDateTime.now(clock));

        PaymentAttempt attempt = paymentDomain.createSuccessAttempt(
                invoiceId, amount, provider, payload, OffsetDateTime.now(clock)
        );

        // 3. Persist
        attempt = paymentAttemptRepository.save(attempt);
        invoiceRepository.save(invoice);

        log.info("PAYMENT_AUDIT: Successful payment for invoice ID: {}, provider: {}, amount: {}, attempt ID: {}", 
                 invoiceId, provider, amount, attempt.getId());
        return attempt;
    }
}
