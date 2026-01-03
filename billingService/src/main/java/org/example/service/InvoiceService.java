package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.InvoiceDomain;
import org.example.entity.Invoice;
import org.example.entity.InvoiceLine;
import org.example.entity.Session;
import org.example.entity.enums.InvoiceStatus;
import org.example.repository.InvoiceRepository;
import org.example.service.interfaces.IInvoiceService;
import org.example.service.interfaces.IPricingRuleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceService implements IInvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final Clock clock;
    private final IPricingRuleService pricingRuleService;
    private final InvoiceDomain invoiceDomain;

    @Override
    @Transactional
    public Invoice createFromSession(Session session) {
        BigDecimal kwh = session.getKwh() != null ? session.getKwh() : BigDecimal.ZERO;
        short hour = (short) ((session.getEndedAt() != null ? session.getEndedAt() : OffsetDateTime.now(clock)).getHour());
        String connectorType = "DEFAULT";

        BigDecimal pricePerKwh = pricingRuleService.getPrice(connectorType, hour);
        
        Invoice invoice = invoiceDomain.create(session.getId(), "EUR", OffsetDateTime.now(clock));
        invoiceDomain.addLine(invoice, hour, kwh, pricePerKwh);

        return invoiceRepository.save(invoice);
    }

    @Transactional
    public Invoice cancel(Long id) {
        Invoice invoice = getById(id);
        invoiceDomain.cancel(invoice);
        return invoiceRepository.save(invoice);
    }

    @Override
    public List<Invoice> list() {
        return invoiceRepository.findAll();
    }

    @Override
    public Invoice getById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found with id: " + id));
    }
}
