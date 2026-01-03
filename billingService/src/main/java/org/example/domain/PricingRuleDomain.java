package org.example.domain;

import org.example.entity.PricingRule;
import org.example.exception.DomainValidationException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PricingRuleDomain {

    public void validate(String connectorType, short hour, BigDecimal pricePerKwh) {
        if (connectorType == null || connectorType.trim().isEmpty()) {
            throw new DomainValidationException("Connector type cannot be empty");
        }
        if (hour < 0 || hour > 23) {
            throw new DomainValidationException("Hour must be between 0 and 23");
        }
        if (pricePerKwh == null || pricePerKwh.compareTo(BigDecimal.ZERO) < 0) {
            throw new DomainValidationException("Price per kWh cannot be negative");
        }
    }

    public void update(PricingRule rule, String connectorType, short hour, BigDecimal pricePerKwh) {
        validate(connectorType, hour, pricePerKwh);
        rule.setConnectorType(connectorType);
        rule.setHour(hour);
        rule.setPricePerKwh(pricePerKwh);
    }
}
