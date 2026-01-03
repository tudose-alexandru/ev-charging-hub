package org.example.domain;

import lombok.extern.slf4j.Slf4j;
import org.example.entity.InvoiceLine;
import org.example.exception.DomainValidationException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@Slf4j
public class InvoiceLineDomain {

    public void validate(short hour, BigDecimal kwh, BigDecimal pricePerKwh) {
        log.debug("Domain: Validating invoice line - hour: {}, kWh: {}, price: {}", hour, kwh, pricePerKwh);
        if (kwh == null || kwh.compareTo(BigDecimal.ZERO) < 0) {
            log.warn("Domain: Invalid invoice line - negative kWh: {}", kwh);
            throw new DomainValidationException("kWh cannot be negative");
        }
        if (pricePerKwh == null || pricePerKwh.compareTo(BigDecimal.ZERO) < 0) {
            log.warn("Domain: Invalid invoice line - negative price: {}", pricePerKwh);
            throw new DomainValidationException("Price per kWh cannot be negative");
        }
        if (hour < 0 || hour > 23) {
            log.warn("Domain: Invalid invoice line - hour {} out of range", hour);
            throw new DomainValidationException("Hour must be between 0 and 23");
        }
    }

    public InvoiceLine create(short hour, BigDecimal kwh, BigDecimal pricePerKwh) {
        log.debug("Domain: Creating invoice line - hour: {}, kWh: {}, price: {}", hour, kwh, pricePerKwh);
        validate(hour, kwh, pricePerKwh);
        
        BigDecimal lineAmount = kwh.multiply(pricePerKwh).setScale(2, RoundingMode.HALF_UP);
        log.debug("Domain: Calculated line amount: {}", lineAmount);
        
        return InvoiceLine.builder()
                .hour(hour)
                .kwh(kwh)
                .pricePerKwh(pricePerKwh)
                .lineAmount(lineAmount)
                .build();
    }
}
