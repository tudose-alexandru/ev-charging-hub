package org.example.mapper;

import org.example.dto.SessionCreateDTO;
import org.example.dto.SessionDTO;
import org.example.entity.Session;
import org.springframework.stereotype.Component;

@Component
public class SessionMapper {

    public SessionDTO toDTO(Session entity) {
        if (entity == null) return null;
        return SessionDTO.builder()
                .id(entity.getId())
                .reservationId(entity.getReservationId())
                .connectorId(entity.getConnectorId())
                .kwh(entity.getKwh())
                .startedAt(entity.getStartedAt())
                .endedAt(entity.getEndedAt())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .version(entity.getVersion())
                .build();
    }

    public Session toEntity(SessionCreateDTO dto) {
        if (dto == null) return null;
        Session entity = new Session();
        entity.setReservationId(dto.reservationId());
        entity.setConnectorId(dto.connectorId());
        return entity;
    }
}
