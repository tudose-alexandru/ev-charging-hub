package org.example.mapper;

import org.example.dto.ConnectorAvailabilityDTO;
import org.example.dto.ConnectorCreateDTO;
import org.example.dto.ConnectorDTO;
import org.example.entity.ConnectorEntity;
import org.springframework.stereotype.Component;

@Component
public class ConnectorMapper {

    public ConnectorDTO toDTO(ConnectorEntity entity) {
        if (entity == null) return null;
        return ConnectorDTO.builder()
                .id(entity.getId())
                // Extragem ID-ul stației din entitatea 'station'
                .stationId(entity.getStation() != null ? entity.getStation().getId() : null)
                .type(entity.getType())
                .status(entity.getStatus())
                .lastUpdated(entity.getLastUpdated())
                .build();
    }

    public ConnectorEntity toEntity(ConnectorCreateDTO dto) {
        if (dto == null) return null;
        ConnectorEntity entity = new ConnectorEntity();
        entity.setType(dto.type());
        return entity;
    }

    public ConnectorAvailabilityDTO toAvailabilityDTO(ConnectorEntity entity) {
        if (entity == null) return null;
        return ConnectorAvailabilityDTO.builder()
                .id(entity.getId())
                .type(entity.getType())
                .status(entity.getStatus())
                .build();
    }
}