package org.example.service;

import lombok.RequiredArgsConstructor;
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

    @Override
    @Transactional
    public Invoice createFromSession(Session session) {
        BigDecimal kwh = session.getKwh() != null ? session.getKwh() : BigDecimal.ZERO;
        short hour = (short) ((session.getEndedAt() != null ? session.getEndedAt() : OffsetDateTime.now(clock)).getHour());
        String connectorType = "DEFAULT";

        BigDecimal pricePerKwh = pricingRuleService.getPrice(connectorType, hour)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal lineAmount = kwh.multiply(pricePerKwh)
                .setScale(2, RoundingMode.HALF_UP);

        Invoice invoice = new Invoice();
        invoice.setSessionId(session.getId());
        invoice.setAmount(lineAmount.setScale(2, RoundingMode.HALF_UP));
        invoice.setCurrency("EUR");
        invoice.setStatus(InvoiceStatus.OPEN);
        invoice.setCreatedAt(OffsetDateTime.now(clock));

        InvoiceLine line = new InvoiceLine();
        line.setHour(hour);
        line.setKwh(kwh);
        line.setPricePerKwh(pricePerKwh);
        line.setLineAmount(lineAmount);
        invoice.addLine(line);

        invoice = invoiceRepository.save(invoice);

        return invoice;
    }

//    @Transactional
//    public Invoice cancel(Long id) {
//        Invoice invoice = invoiceRepository.findById(id)
//                .orElseThrow(() -> new IllegalArgumentException("Invoice not found with id: " + id));
//        if (invoice.getStatus() != InvoiceStatus.OPEN) {
//            throw new IllegalArgumentException("Only OPEN invoices can be voided");
//        }
//        invoice.setStatus(InvoiceStatus.VOID);
//        return invoiceRepository.save(invoice);
//    }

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
