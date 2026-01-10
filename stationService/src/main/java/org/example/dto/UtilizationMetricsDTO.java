package org.example.dto;

import lombok.Builder;
import java.math.BigDecimal;

@Builder
public record UtilizationMetricsDTO(
        Long stationId,
        BigDecimal utilizationPercentage,
        BigDecimal totalRevenue,
        Double totalSessionHours
) {}
