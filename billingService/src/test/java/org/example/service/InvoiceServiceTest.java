package org.example.service;

import org.example.domain.InvoiceDomain;
import org.example.entity.Invoice;
import org.example.entity.Session;
import org.example.repository.InvoiceRepository;
import org.example.service.interfaces.IPricingRuleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private Clock clock;
    @Mock
    private IPricingRuleService pricingRuleService;
    @Mock
    private InvoiceDomain invoiceDomain;

    @InjectMocks
    private InvoiceService service;

    @BeforeEach
    void setUp() {
        lenient().when(clock.getZone()).thenReturn(ZoneId.of("UTC"));
        lenient().when(clock.instant()).thenReturn(Instant.parse("2026-01-03T12:00:00Z"));
    }

    @Test
    void createFromSession_ShouldCreateAndSave() {
        Session session = new Session();
        session.setId(100L);
        session.setKwh(BigDecimal.TEN);
        session.setEndedAt(OffsetDateTime.now());
        
        Invoice invoice = new Invoice();
        when(pricingRuleService.getPrice(anyString(), anyShort(), any())).thenReturn(BigDecimal.ONE);
        when(invoiceDomain.create(eq(100L), eq("EUR"), any())).thenReturn(invoice);
        when(invoiceRepository.save(invoice)).thenReturn(invoice);
        
        Invoice result = service.createFromSession(session, null);
        
        assertNotNull(result);
        verify(invoiceDomain).addLine(eq(invoice), anyShort(), eq(BigDecimal.TEN), eq(BigDecimal.ONE));
        verify(invoiceRepository).save(invoice);
    }

    @Test
    void cancel_ShouldUpdateStatusAndSave() {
        Invoice invoice = new Invoice();
        when(invoiceRepository.findById(1L)).thenReturn(Optional.of(invoice));
        when(invoiceRepository.save(invoice)).thenReturn(invoice);
        
        Invoice result = service.cancel(1L);
        
        assertNotNull(result);
        verify(invoiceDomain).cancel(invoice);
        verify(invoiceRepository).save(invoice);
    }

    @Test
    void cancel_ShouldThrow_WhenNotFound() {
        when(invoiceRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.cancel(1L));
    }

    @Test
    void list_ShouldReturnAll() {
        List<Invoice> invoices = List.of(new Invoice(), new Invoice());
        when(invoiceRepository.findAll()).thenReturn(invoices);
        
        List<Invoice> result = service.list();
        
        assertEquals(2, result.size());
    }

    @Test
    void getById_ShouldReturnInvoice_WhenExists() {
        Invoice invoice = new Invoice();
        when(invoiceRepository.findById(1L)).thenReturn(Optional.of(invoice));
        
        Invoice result = service.getById(1L);
        
        assertNotNull(result);
    }

    @Test
    void getById_ShouldThrow_WhenNotFound() {
        when(invoiceRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.getById(1L));
    }
}
