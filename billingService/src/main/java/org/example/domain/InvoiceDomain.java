package org.example.domain;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.entity.Invoice;
import org.example.entity.InvoiceLine;
import org.example.entity.enums.InvoiceStatus;
import org.example.exception.DomainValidationException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class InvoiceDomain {

    private final InvoiceLineDomain invoiceLineDomain;

    public Invoice create(Long sessionId, String currency, OffsetDateTime createdAt) {
        log.debug("Domain: Creating invoice for session: {}", sessionId);
        Invoice invoice = new Invoice();
        invoice.setSessionId(sessionId);
        invoice.setCurrency(currency);
        invoice.setStatus(InvoiceStatus.OPEN);
        invoice.setCreatedAt(createdAt);
        invoice.setAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        return invoice;
    }

    public void addLine(Invoice invoice, short hour, BigDecimal kwh, BigDecimal pricePerKwh) {
        log.debug("Domain: Adding line to invoice for hour: {}, kWh: {}, price: {}", hour, kwh, pricePerKwh);
        InvoiceLine line = invoiceLineDomain.create(hour, kwh, pricePerKwh);
        invoice.addLine(line);
        recalculateAmount(invoice);
    }

    public void recalculateAmount(Invoice invoice) {
        BigDecimal total = invoice.getLines().stream()
                .map(InvoiceLine::getLineAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        log.debug("Domain: Recalculated invoice amount: {}", total);
        invoice.setAmount(total);
    }

    public void pay(Invoice invoice, OffsetDateTime paidAt) {
        if (invoice.getStatus() != InvoiceStatus.OPEN) {
            log.warn("Domain: Cannot pay invoice {} in status {}", invoice.getId(), invoice.getStatus());
            throw new DomainValidationException("Invoice is not payable in its current status: " + invoice.getStatus());
        }
        invoice.setStatus(InvoiceStatus.PAID);
        invoice.setPaidAt(paidAt);
        log.debug("Domain: Invoice {} marked as PAID", invoice.getId());
    }

    public void cancel(Invoice invoice) {
        if (invoice.getStatus() != InvoiceStatus.OPEN) {
            log.warn("Domain: Cannot cancel invoice {} in status {}", invoice.getId(), invoice.getStatus());
            throw new DomainValidationException("Only OPEN invoices can be voided");
        }
        invoice.setStatus(InvoiceStatus.VOID);
        log.debug("Domain: Invoice {} marked as VOID", invoice.getId());
    }
}
