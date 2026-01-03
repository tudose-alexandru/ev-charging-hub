package org.example.domain;

import org.example.entity.InvoiceLine;
import org.example.exception.DomainValidationException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class InvoiceLineDomain {

    public void validate(short hour, BigDecimal kwh, BigDecimal pricePerKwh) {
        if (kwh == null || kwh.compareTo(BigDecimal.ZERO) < 0) {
            throw new DomainValidationException("kWh cannot be negative");
        }
        if (pricePerKwh == null || pricePerKwh.compareTo(BigDecimal.ZERO) < 0) {
            throw new DomainValidationException("Price per kWh cannot be negative");
        }
        if (hour < 0 || hour > 23) {
            throw new DomainValidationException("Hour must be between 0 and 23");
        }
    }

    public InvoiceLine create(short hour, BigDecimal kwh, BigDecimal pricePerKwh) {
        validate(hour, kwh, pricePerKwh);
        
        BigDecimal lineAmount = kwh.multiply(pricePerKwh).setScale(2, RoundingMode.HALF_UP);
        
        return InvoiceLine.builder()
                .hour(hour)
                .kwh(kwh)
                .pricePerKwh(pricePerKwh)
                .lineAmount(lineAmount)
                .build();
    }
}
