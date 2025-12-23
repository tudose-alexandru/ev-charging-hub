package org.example.mapper;

import lombok.RequiredArgsConstructor;
import org.example.dto.StationAvailabilityDTO;
import org.example.dto.StationCreateDTO;
import org.example.dto.StationDTO;
import org.example.entity.StationEntity;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class StationMapper {

    private final ConnectorMapper connectorMapper;

    public StationDTO toDTO(StationEntity entity) {
        if (entity == null) return null;
        return StationDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .latitude(entity.getLatitude())
                .longitude(entity.getLongitude())
                .location(entity.getLocation())
                .connectors(
                        entity.getConnectors() == null ? Collections.emptyList() :
                                entity.getConnectors().stream()
                                        .map(connectorMapper::toDTO)
                                        .collect(Collectors.toList())
                )
                .build();
    }


    public StationEntity toEntity(StationCreateDTO dto) {
        if (dto == null) return null;
        StationEntity entity = new StationEntity();
        entity.setName(dto.name());
        entity.setLatitude(dto.latitude());
        entity.setLongitude(dto.longitude());
        entity.setLocation(dto.location());
        return entity;
    }


    public StationAvailabilityDTO toAvailabilityDTO(StationEntity entity) {
        if (entity == null) return null;
        return StationAvailabilityDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .connectors(
                        entity.getConnectors() == null ? Collections.emptyList() :
                                entity.getConnectors().stream()
                                        .map(connectorMapper::toAvailabilityDTO)
                                        .collect(Collectors.toList())
                )
                .build();
    }
}