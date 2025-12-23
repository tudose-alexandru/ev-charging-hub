package org.example.dto;

import lombok.Builder;
import java.util.List;

@Builder
public record StationDTO(
        Long id,
        String name,
        Double latitude,
        Double longitude,
        String location,
        List<ConnectorDTO> connectors // Vezi ConnectorDTO mai jos
) { }