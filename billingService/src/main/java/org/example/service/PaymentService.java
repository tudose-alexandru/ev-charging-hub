package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Invoice;
import org.example.entity.PaymentAttempt;
import org.example.entity.enums.InvoiceStatus;
import org.example.entity.enums.PaymentStatus;
import org.example.repository.InvoiceRepository;
import org.example.repository.PaymentAttemptRepository;
import org.example.service.interfaces.IPaymentService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class PaymentService implements IPaymentService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentAttemptRepository paymentAttemptRepository;

    @Override
    public PaymentAttempt payInvoice(Long invoiceId, BigDecimal amount, String provider, String payload) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found with id: " + invoiceId));

        PaymentAttempt attempt = new PaymentAttempt();
        attempt.setInvoiceId(invoiceId);
        attempt.setAmount(amount);
        attempt.setProvider(provider);
        attempt.setPayload(payload);
        attempt.setStatus(PaymentStatus.SUCCESS);
        attempt.setCreatedAt(OffsetDateTime.now());

        attempt = paymentAttemptRepository.save(attempt);

        invoice.setStatus(InvoiceStatus.PAID);
        invoice.setPaidAt(OffsetDateTime.now());
        invoiceRepository.save(invoice);

        return attempt;
    }
}
