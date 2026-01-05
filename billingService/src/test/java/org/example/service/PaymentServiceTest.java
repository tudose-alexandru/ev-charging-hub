package org.example.service;

import org.example.domain.InvoiceDomain;
import org.example.domain.PaymentDomain;
import org.example.entity.Invoice;
import org.example.entity.PaymentAttempt;
import org.example.repository.InvoiceRepository;
import org.example.repository.PaymentAttemptRepository;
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
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private PaymentAttemptRepository paymentAttemptRepository;
    @Mock
    private InvoiceDomain invoiceDomain;
    @Mock
    private PaymentDomain paymentDomain;
    
    @Mock
    private Clock clock;

    @InjectMocks
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        lenient().when(clock.getZone()).thenReturn(ZoneId.of("UTC"));
        lenient().when(clock.instant()).thenReturn(Instant.parse("2026-01-03T12:00:00Z"));
    }

    @Test
    void payInvoice_ShouldSucceed_WhenInvoiceExists() {
        // Since clock is final and injected via constructor, we need to ensure it's handled.
        // MockitoExtension handles constructor injection if there's only one constructor.
        
        Long invoiceId = 1L;
        BigDecimal amount = BigDecimal.TEN;
        Invoice invoice = new Invoice();
        PaymentAttempt attempt = new PaymentAttempt();
        attempt.setId(10L);

        when(invoiceRepository.findById(invoiceId)).thenReturn(Optional.of(invoice));
        when(paymentDomain.createSuccessAttempt(eq(invoiceId), eq(amount), anyString(), anyString(), any())).thenReturn(attempt);
        when(paymentAttemptRepository.save(any())).thenReturn(attempt);

        PaymentAttempt result = paymentService.payInvoice(invoiceId, amount, "STRIPE", "payload");

        assertNotNull(result);
        assertEquals(10L, result.getId());
        verify(invoiceDomain).pay(eq(invoice), any());
        verify(invoiceRepository).save(invoice);
        verify(paymentAttemptRepository).save(attempt);
    }

    @Test
    void payInvoice_ShouldThrow_WhenInvoiceNotFound() {
        when(invoiceRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> paymentService.payInvoice(1L, BigDecimal.TEN, "S", "P"));
    }
}
