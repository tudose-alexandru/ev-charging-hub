package org.example.domain;

import org.example.entity.Invoice;
import org.example.entity.InvoiceLine;
import org.example.entity.enums.InvoiceStatus;
import org.example.exception.DomainValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceDomainTest {

    @Mock
    private InvoiceLineDomain invoiceLineDomain;

    @InjectMocks
    private InvoiceDomain domain;

    @Test
    void create_ShouldInitializeInvoice() {
        OffsetDateTime now = OffsetDateTime.now();
        Invoice invoice = domain.create(1L, "EUR", now);
        
        assertEquals(1L, invoice.getSessionId());
        assertEquals("EUR", invoice.getCurrency());
        assertEquals(InvoiceStatus.OPEN, invoice.getStatus());
        assertEquals(now, invoice.getCreatedAt());
        assertEquals(BigDecimal.ZERO.setScale(2), invoice.getAmount());
    }

    @Test
    void addLine_ShouldAddLineAndRecalculate() {
        Invoice invoice = new Invoice();
        invoice.setLines(new ArrayList<>());
        InvoiceLine line = InvoiceLine.builder().lineAmount(new BigDecimal("10.00")).build();
        
        when(invoiceLineDomain.create((short) 10, BigDecimal.TEN, BigDecimal.ONE)).thenReturn(line);
        
        domain.addLine(invoice, (short) 10, BigDecimal.TEN, BigDecimal.ONE);
        
        assertEquals(1, invoice.getLines().size());
        assertEquals(new BigDecimal("10.00"), invoice.getAmount());
    }

    @Test
    void pay_ShouldChangeStatus_WhenOpen() {
        Invoice invoice = new Invoice();
        invoice.setStatus(InvoiceStatus.OPEN);
        OffsetDateTime now = OffsetDateTime.now();
        
        domain.pay(invoice, now);
        
        assertEquals(InvoiceStatus.PAID, invoice.getStatus());
        assertEquals(now, invoice.getPaidAt());
    }

    @Test
    void pay_ShouldThrow_WhenNotOpen() {
        Invoice invoice = new Invoice();
        invoice.setStatus(InvoiceStatus.PAID);
        assertThrows(DomainValidationException.class, () -> domain.pay(invoice, OffsetDateTime.now()));
    }

    @Test
    void cancel_ShouldChangeStatus_WhenOpen() {
        Invoice invoice = new Invoice();
        invoice.setStatus(InvoiceStatus.OPEN);
        
        domain.cancel(invoice);
        
        assertEquals(InvoiceStatus.VOID, invoice.getStatus());
    }

    @Test
    void cancel_ShouldThrow_WhenNotOpen() {
        Invoice invoice = new Invoice();
        invoice.setStatus(InvoiceStatus.VOID);
        assertThrows(DomainValidationException.class, () -> domain.cancel(invoice));
    }
}
