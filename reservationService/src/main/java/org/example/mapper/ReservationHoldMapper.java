package org.example.mapper;

import org.example.dto.ReservationHoldDTO;
import org.example.dto.CreateReservationHoldDTO;
import org.example.entity.ReservationHoldEntity;
import org.springframework.stereotype.Component;

@Component
public class ReservationHoldMapper {

    public ReservationHoldEntity toEntity(CreateReservationHoldDTO dto) {
        if (dto == null) {
            return null;
        }

        return ReservationHoldEntity.builder()
                .userId(dto.getUserId())
                .connectorId(dto.getConnectorId())
                .startTs(dto.getStartTs())
                .endTs(dto.getEndTs())
                .expiresAt(dto.getExpiresAt())
                .build();
    }

    public ReservationHoldDTO toDTO(ReservationHoldEntity entity) {
        if (entity == null) {
            return null;
        }

        return ReservationHoldDTO.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .connectorId(entity.getConnectorId())
                .startTs(entity.getStartTs())
                .endTs(entity.getEndTs())
                .expiresAt(entity.getExpiresAt())
                .build();
    }
}