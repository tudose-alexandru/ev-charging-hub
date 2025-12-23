package org.example.mapper;

import org.example.dto.ReservationAuditDTO;
import org.example.entity.ReservationAuditEntity;
import org.springframework.stereotype.Component;

@Component
public class ReservationAuditMapper {

    public ReservationAuditDTO toDTO(ReservationAuditEntity entity) {
        if (entity == null) {
            return null;
        }

        return ReservationAuditDTO.builder()
                .id(entity.getId())
                .reservationId(entity.getReservationId())
                .oldStatus(entity.getOldStatus())
                .newStatus(entity.getNewStatus())
                .changedAt(entity.getChangedAt())
                .build();
    }

    public ReservationAuditEntity toEntity(Long reservationId, String oldStatus, String newStatus) {
        return ReservationAuditEntity.builder()
                .reservationId(reservationId)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .build();
    }
}