package org.example.dto;

import lombok.Builder;
import java.time.OffsetDateTime;

@Builder
public record ConnectorDTO(
        Long id,
        Long stationId,
        String type,
        String status,
        OffsetDateTime lastUpdated
) { }
