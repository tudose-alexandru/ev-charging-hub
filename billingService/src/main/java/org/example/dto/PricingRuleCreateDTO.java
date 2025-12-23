package org.example.dto;

import lombok.Builder;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Builder
public record PricingRuleCreateDTO(
        @NotBlank String connectorType,
        @NotNull @Min(0) @Max(23) Short hour,
        @NotNull @Positive BigDecimal pricePerKwh
) { }
