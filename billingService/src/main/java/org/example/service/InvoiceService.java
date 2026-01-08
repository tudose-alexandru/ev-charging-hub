package org.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.InvoiceDomain;
import org.example.entity.Invoice;
import org.example.entity.Session;
import org.example.repository.InvoiceRepository;
import org.example.service.interfaces.IInvoiceService;
import org.example.service.interfaces.IPricingRuleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Implementation of {@link IInvoiceService}.
 * Provides functionality for creating, retrieving, and cancelling invoices.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceService implements IInvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final Clock clock;
    private final IPricingRuleService pricingRuleService;
    private final InvoiceDomain invoiceDomain;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Invoice createFromSession(Session session) {
        log.info("Creating invoice for session ID: {}", session.getId());
        BigDecimal kwh = session.getKwh() != null ? session.getKwh() : BigDecimal.ZERO;
        short hour = (short) ((session.getEndedAt() != null ? session.getEndedAt() : OffsetDateTime.now(clock)).getHour());
        String connectorType = "DEFAULT";

        BigDecimal pricePerKwh = pricingRuleService.getPrice(connectorType, hour);
        
        Invoice invoice = invoiceDomain.create(session.getId(), "EUR", OffsetDateTime.now(clock));
        invoiceDomain.addLine(invoice, hour, kwh, pricePerKwh);

        Invoice saved = invoiceRepository.save(invoice);
        log.info("Invoice created: {} for session: {}", saved.getId(), session.getId());
        return saved;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Invoice cancel(Long id) {
        log.info("Cancelling invoice ID: {}", id);
        Invoice invoice = getById(id);
        invoiceDomain.cancel(invoice);
        Invoice saved = invoiceRepository.save(invoice);
        log.info("Invoice {} cancelled", id);
        return saved;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Invoice> list() {
        log.debug("Listing all invoices");
        return invoiceRepository.findAll();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Invoice getById(Long id) {
        log.debug("Getting invoice by ID: {}", id);
        return invoiceRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Invoice not found with id: {}", id);
                    return new IllegalArgumentException("Invoice not found with id: " + id);
                });
    }
}
