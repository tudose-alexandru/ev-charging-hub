package org.example.domain;

import lombok.extern.slf4j.Slf4j;
import org.example.entity.ReservationAuditEntity;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
@Slf4j
public class ReservationAuditDomain {

    public ReservationAuditEntity create(Long reservationId, String oldStatus, String newStatus) {
        log.debug("Domain: Creating audit record for Reservation ID: {} | {} -> {}", reservationId, oldStatus, newStatus);

        ReservationAuditEntity entity = new ReservationAuditEntity();
        entity.setReservationId(reservationId);
        entity.setOldStatus(oldStatus);
        entity.setNewStatus(newStatus);
        entity.setChangedAt(OffsetDateTime.now());

        return entity;
    }
}