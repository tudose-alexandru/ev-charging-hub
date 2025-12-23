package org.example.service.interfaces;

import org.example.dto.CreateReservationDTO;
import org.example.dto.ReservationDTO;
import org.example.dto.SearchReservationsDTO;
import org.example.dto.ValidateTimeslotDTO;

import java.util.List;

public interface ReservationService {

    ReservationDTO createReservation(CreateReservationDTO createReservationDTO);

    void cancelReservation(Long id);

    ReservationDTO getReservation(Long id);

    List<ReservationDTO> searchReservations(SearchReservationsDTO searchDTO);

    boolean validateTimeslot(ValidateTimeslotDTO validateDTO);
}