package org.example.service.interfaces;

import org.example.dto.ReservationAuditDTO;

import java.util.List;

public interface ReservationAuditService {

    void createAudit(Long reservationId, String oldStatus, String newStatus);

    List<ReservationAuditDTO> getAuditHistory(Long reservationId);
}