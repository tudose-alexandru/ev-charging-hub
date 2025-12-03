package org.example.mapper;

import org.example.dto.ReservationDTO;
import org.example.dto.CreateReservationDTO;
import org.example.entity.ReservationEntity;
import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {

    public ReservationEntity toEntity(CreateReservationDTO dto) {
        if (dto == null) {
            return null;
        }

        return ReservationEntity.builder()
                .userId(dto.getUserId())
                .connectorId(dto.getConnectorId())
                .startTs(dto.getStartTs())
                .endTs(dto.getEndTs())
                .build();
    }

    public ReservationDTO toDTO(ReservationEntity entity) {
        if (entity == null) {
            return null;
        }

        return ReservationDTO.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .connectorId(entity.getConnectorId())
                .startTs(entity.getStartTs())
                .endTs(entity.getEndTs())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}