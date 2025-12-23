package org.example.service.interfaces;

import org.example.dto.CreateReservationHoldDTO;
import org.example.dto.ReservationHoldDTO;

import java.util.List;

public interface ReservationHoldService {

    ReservationHoldDTO createHold(CreateReservationHoldDTO createDTO);

    void releaseHold(Long id);

    ReservationHoldDTO getHold(Long id);

    List<ReservationHoldDTO> getHoldsByUser(Long userId);

    void cleanupExpiredHolds();
}