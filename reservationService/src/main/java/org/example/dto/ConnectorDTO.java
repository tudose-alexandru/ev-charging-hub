package org.example.dto;

import lombok.Builder;
import org.example.entity.enums.ConnectorStatus;
import java.time.OffsetDateTime;

@Builder
public record ConnectorDTO(
        Long id,
        Long stationId,
        String type,
        ConnectorStatus status,
        OffsetDateTime lastUpdated
) { }
