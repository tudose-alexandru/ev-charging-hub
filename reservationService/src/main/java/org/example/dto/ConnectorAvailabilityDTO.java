package org.example.dto;

import lombok.Builder;
import org.example.entity.enums.ConnectorStatus;

@Builder
public record ConnectorAvailabilityDTO(
        Long id,
        String type,
        ConnectorStatus status
) { }
