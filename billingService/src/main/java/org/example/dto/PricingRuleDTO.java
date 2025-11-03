package org.example.dto;

import lombok.Builder;
import java.math.BigDecimal;

@Builder
public record PricingRuleDTO(
        Long id,
        String connectorType,
        Short hour,
        BigDecimal pricePerKwh
) { }
