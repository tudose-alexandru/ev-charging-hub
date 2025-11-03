package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Invoice;
import org.example.entity.InvoiceLine;
import org.example.entity.Session;
import org.example.entity.enums.InvoiceStatus;
import org.example.repository.InvoiceLineRepository;
import org.example.repository.InvoiceRepository;
import org.example.service.interfaces.IInvoiceService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceService implements IInvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceLineRepository invoiceLineRepository;

    @Override
    public Invoice createFromSession(Session session) {
        Invoice invoice = new Invoice();
        invoice.setSessionId(session.getId());
        // aici sigur vei pune calculul real, deocamdată punem kwh ca amount
        invoice.setAmount(session.getKwh() != null ? session.getKwh() : BigDecimal.ZERO);
        invoice.setCurrency("EUR");
        invoice.setStatus(InvoiceStatus.OPEN);
        invoice.setCreatedAt(OffsetDateTime.now());

        invoice = invoiceRepository.save(invoice);

        InvoiceLine line = new InvoiceLine();
        line.setInvoiceId(invoice.getId());
        line.setKwh(session.getKwh());
        line.setPricePerKwh(BigDecimal.ONE);
        line.setLineAmount(session.getKwh());
        invoiceLineRepository.save(line);

        return invoice;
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
