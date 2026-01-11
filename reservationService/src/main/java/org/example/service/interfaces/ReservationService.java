package org.example.service.interfaces;

import org.example.dto.CreateReservationDTO;
import org.example.dto.ReservationDTO;
import org.example.dto.SearchReservationsDTO;
import org.example.dto.ValidateTimeslotDTO;

import java.util.List;

/**
 * Service interface for managing connector reservations.
 * Provides functionality for creating, cancelling, and searching reservations.
 *
 * @author Alexandru Iosif
 * @version 1.0
 */
public interface ReservationService {

    /**
     * Creates a new reservation for a connector.
     *
     * @param createReservationDTO the data transfer object containing reservation details
     * @return the created reservation as a DTO
     */
    ReservationDTO createReservation(CreateReservationDTO createReservationDTO);

    /**
     * Cancels an existing reservation.
     *
     * @param id the unique identifier of the reservation to cancel
     */
    void cancelReservation(Long id);

    /**
     * Retrieves a specific reservation by its unique identifier.
     *
     * @param id the unique identifier of the reservation
     * @return the reservation DTO
     * @throws RuntimeException if the reservation is not found
     */
    ReservationDTO getReservation(Long id);

    /**
     * Searches for reservations based on various criteria.
     *
     * @param searchDTO the data transfer object containing search filters
     * @return a list of matching reservation DOs
     */
    List<ReservationDTO> searchReservations(SearchReservationsDTO searchDTO);

    /**
     * Validates if a specific timeslot is available for reservation on a connector.
     *
     * @param validateDTO the data transfer object containing timeslot and connector details
     * @return true if the timeslot is available, false otherwise
     */
    boolean validateTimeslot(ValidateTimeslotDTO validateDTO);

    /**
     * Checks if a user is eligible to make a new reservation.
     *
     * @param userId the unique identifier of the user
     * @return true if the user is eligible, false otherwise
     */
    boolean checkUserEligibility(Long userId);

    /**
     * Creates a new reservation after validating connector availability and user eligibility.
     *
     * @param createReservationDTO the data transfer object containing reservation details
     * @return the created reservation as a DTO
     */
    ReservationDTO createValidatedBooking(CreateReservationDTO createReservationDTO);
}