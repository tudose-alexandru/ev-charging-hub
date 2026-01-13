package org.example.service.interfaces;

import org.example.dto.ReservationAuditDTO;

import java.util.List;

/**
 * Service interface for tracking reservation status changes.
 * Provides auditing capabilities to monitor the history of reservations.
 *
 * @author Alexandru Iosif
 * @version 2.0
 */
public interface ReservationAuditService {

    /**
     * Creates a new audit record for a reservation status change.
     *
     * @param reservationId the unique identifier of the reservation
     * @param oldStatus the status before the change
     * @param newStatus the status after the change
     */
    void createAudit(Long reservationId, String oldStatus, String newStatus);

    /**
     * Retrieves the complete audit history for a specific reservation.
     *
     * @param reservationId the unique identifier of the reservation
     * @return a list of audit records as DTOs, ordered by change date
     */
    List<ReservationAuditDTO> getAuditHistory(Long reservationId);
}