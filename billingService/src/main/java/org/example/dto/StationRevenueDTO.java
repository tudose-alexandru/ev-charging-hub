package org.example.dto;

import lombok.Builder;
import java.math.BigDecimal;

@Builder
public record StationRevenueDTO(
        Long stationId,
        BigDecimal totalRevenue,
        String currency
) { }
