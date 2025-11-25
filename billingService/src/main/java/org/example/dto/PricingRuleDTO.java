package org.example.dto;

import lombok.Builder;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Builder
public record PricingRuleDTO(
        @NotNull String connectorType,
        @NotNull Short hour,
        @NotNull BigDecimal pricePerKwh
) { }
