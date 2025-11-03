package org.example.service.interfaces;

import org.example.entity.PricingRule;

import java.math.BigDecimal;

public interface IPricingRuleService {

    PricingRule create(PricingRule rule);

    PricingRule update(Long id, String connectorType, short hour, java.math.BigDecimal pricePerKwh);

    BigDecimal getPrice(String connectorType, short hour);

    void delete(Long id);
}
