package org.example.domain;

import org.example.entity.PricingRule;
import org.example.exception.DomainValidationException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class PricingRuleDomainTest {

    private final PricingRuleDomain pricingRuleDomain = new PricingRuleDomain();

    @Test
    void validate_ShouldPass_WhenDataIsValid() {
        assertDoesNotThrow(() -> pricingRuleDomain.validate("AC", (short) 10, BigDecimal.TEN));
    }

    @Test
    void validate_ShouldThrow_WhenConnectorTypeIsEmpty() {
        assertThrows(DomainValidationException.class, () -> pricingRuleDomain.validate("", (short) 10, BigDecimal.TEN));
    }

    @Test
    void validate_ShouldThrow_WhenHourIsInvalid() {
        assertThrows(DomainValidationException.class, () -> pricingRuleDomain.validate("AC", (short) 25, BigDecimal.TEN));
    }

    @Test
    void validate_ShouldThrow_WhenPriceIsNegative() {
        assertThrows(DomainValidationException.class, () -> pricingRuleDomain.validate("AC", (short) 10, new BigDecimal("-1")));
    }

    @Test
    void update_ShouldUpdateFields_WhenDataIsValid() {
        PricingRule rule = new PricingRule();
        rule.setId(1L);
        pricingRuleDomain.update(rule, "DC", (short) 15, BigDecimal.valueOf(0.5));
        assertEquals("DC", rule.getConnectorType());
        assertEquals((short) 15, rule.getHour());
        assertEquals(BigDecimal.valueOf(0.5), rule.getPricePerKwh());
    }
}
