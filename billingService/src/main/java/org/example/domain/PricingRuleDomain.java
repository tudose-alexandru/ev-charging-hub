package org.example.domain;

import lombok.extern.slf4j.Slf4j;
import org.example.entity.PricingRule;
import org.example.exception.DomainValidationException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Slf4j
public class PricingRuleDomain {

    public void validate(String connectorType, short hour, BigDecimal pricePerKwh) {
        log.debug("Domain: Validating pricing rule - connector: {}, hour: {}, price: {}", connectorType, hour, pricePerKwh);
        if (connectorType == null || connectorType.trim().isEmpty()) {
            log.warn("Domain: Invalid pricing rule - connector type cannot be empty");
            throw new DomainValidationException("Connector type cannot be empty");
        }
        if (hour < 0 || hour > 23) {
            log.warn("Domain: Invalid pricing rule - hour {} out of range", hour);
            throw new DomainValidationException("Hour must be between 0 and 23");
        }
        if (pricePerKwh == null || pricePerKwh.compareTo(BigDecimal.ZERO) < 0) {
            log.warn("Domain: Invalid pricing rule - price {} cannot be negative", pricePerKwh);
            throw new DomainValidationException("Price per kWh cannot be negative");
        }
    }

    public void update(PricingRule rule, String connectorType, short hour, BigDecimal pricePerKwh) {
        log.debug("Domain: Updating pricing rule ID: {}", rule.getId());
        validate(connectorType, hour, pricePerKwh);
        rule.setConnectorType(connectorType);
        rule.setHour(hour);
        rule.setPricePerKwh(pricePerKwh);
    }
}
