package org.example.service.interfaces;

import org.example.dto.CreateReservationHoldDTO;
import org.example.dto.ReservationHoldDTO;

import java.util.List;

/**
 * Service interface for managing reservation holds.
 * A hold is a temporary reservation of a connector before the actual reservation is confirmed.
 *
 * @author Alexandru Iosif
 * @version 1.0
 */
public interface ReservationHoldService {

    /**
     * Creates a new temporary hold on a connector.
     *
     * @param createDTO the data transfer object containing hold details
     * @return the created reservation hold as a DTO
     */
    ReservationHoldDTO createHold(CreateReservationHoldDTO createDTO);

    /**
     * Releases a previously created hold.
     *
     * @param id the unique identifier of the hold to release
     */
    void releaseHold(Long id);

    /**
     * Retrieves a specific reservation hold by its unique identifier.
     *
     * @param id the unique identifier of the hold
     * @return the reservation hold DTO
     * @throws RuntimeException if the hold is not found
     */
    ReservationHoldDTO getHold(Long id);

    /**
     * Retrieves all active holds associated with a specific user.
     *
     * @param userId the unique identifier of the user
     * @return a list of reservation hold DTOs
     */
    List<ReservationHoldDTO> getHoldsByUser(Long userId);

    /**
     * Periodically cleans up expired holds that were not converted to full reservations.
     */
    void cleanupExpiredHolds();
}