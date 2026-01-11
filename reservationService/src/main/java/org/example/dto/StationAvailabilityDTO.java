package org.example.dto;

import lombok.Builder;
import java.util.List;

@Builder
public record StationAvailabilityDTO(
        Long id,
        String name,
        List<ConnectorAvailabilityDTO> connectors
) { }
