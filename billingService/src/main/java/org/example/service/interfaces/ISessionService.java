package org.example.service.interfaces;

import org.example.entity.Session;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Service interface for managing charging sessions.
 * Provides methods to initiate and conclude charging events.
 *
 * @author Andrei Priboi
 * @version 1.0
 */
public interface ISessionService {

    /**
     * Initializes a new charging session.
     * Sets the initial state and start timestamp for the session.
     *
     * @param session the session entity containing reservation details
     * @return the persisted session entity with generated ID
     */
    Session openSession(Session session);

    /**
     * Initializes a new charging session from an existing reservation.
     *
     * @param reservationId the unique identifier of the reservation
     * @return the persisted session entity
     */
    Session initializeFromReservation(Long reservationId);

    /**
     * Finalizes an active charging session.
     * Updates the session with the total energy consumed and the end time.
     *
     * @param sessionId the unique identifier of the session to close
     * @param kwh       the total kilowatt-hours consumed during the session
     * @param endedAt   the timestamp when the physical charging ended
     * @return the updated session entity
     * @throws IllegalArgumentException if the session ID is not found in the repository
     */
    Session closeSession(Long sessionId, BigDecimal kwh, OffsetDateTime endedAt);
}
