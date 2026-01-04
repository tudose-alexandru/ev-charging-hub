package org.example.domain;

import org.example.entity.InvoiceLine;
import org.example.exception.DomainValidationException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.math.RoundingMode;
import static org.junit.jupiter.api.Assertions.*;

class InvoiceLineDomainTest {

    private final InvoiceLineDomain domain = new InvoiceLineDomain();

    @Test
    void validate_ShouldPass_WhenValid() {
        assertDoesNotThrow(() -> domain.validate((short) 10, BigDecimal.TEN, BigDecimal.ONE));
    }

    @Test
    void validate_ShouldThrow_WhenKwhNegative() {
        assertThrows(DomainValidationException.class, () -> domain.validate((short) 10, new BigDecimal("-1"), BigDecimal.ONE));
    }

    @Test
    void validate_ShouldThrow_WhenPriceNegative() {
        assertThrows(DomainValidationException.class, () -> domain.validate((short) 10, BigDecimal.TEN, new BigDecimal("-1")));
    }

    @Test
    void validate_ShouldThrow_WhenHourInvalid() {
        assertThrows(DomainValidationException.class, () -> domain.validate((short) 25, BigDecimal.TEN, BigDecimal.ONE));
    }

    @Test
    void create_ShouldReturnLineWithCorrectAmount() {
        InvoiceLine line = domain.create((short) 10, new BigDecimal("2.5"), new BigDecimal("0.5"));
        assertEquals((short) 10, line.getHour());
        assertEquals(new BigDecimal("2.5"), line.getKwh());
        assertEquals(new BigDecimal("0.5"), line.getPricePerKwh());
        assertEquals(new BigDecimal("1.25").setScale(2, RoundingMode.HALF_UP), line.getLineAmount());
    }
}
