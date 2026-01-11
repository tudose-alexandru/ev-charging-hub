package org.example.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.CreateReservationDTO;
import org.example.dto.ReservationDTO;
import org.example.dto.SearchReservationsDTO;
import org.example.dto.ValidateTimeslotDTO;
import org.example.entity.enums.ReservationStatus;
import org.example.service.interfaces.ReservationService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
@Slf4j
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ReservationDTO> createReservation(@RequestBody CreateReservationDTO createReservationDTO) {
        log.info("REST Request to create reservation for User: {}, Connector: {}",
                createReservationDTO.getUserId(), createReservationDTO.getConnectorId());

        ReservationDTO reservation = reservationService.createReservation(createReservationDTO);

        log.info("REST Response: Created reservation ID: {}", reservation.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(reservation);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        log.info("REST Request to cancel reservation ID: {}", id);

        reservationService.cancelReservation(id);

        log.debug("REST Response: Cancellation successful for ID: {}", id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationDTO> getReservation(@PathVariable Long id) {
        log.debug("REST Request to get reservation ID: {}", id);
        ReservationDTO reservation = reservationService.getReservation(id);
        return ResponseEntity.ok(reservation);
    }

    @GetMapping
    public ResponseEntity<List<ReservationDTO>> searchReservations(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long connectorId,
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime endDate) {

        log.info("REST Request to search reservations [User: {}, Conn: {}, Status: {}]", userId, connectorId, status);

        SearchReservationsDTO searchDTO = SearchReservationsDTO.builder()
                .userId(userId)
                .connectorId(connectorId)
                .status(status)
                .startDate(startDate)
                .endDate(endDate)
                .build();

        List<ReservationDTO> reservations = reservationService.searchReservations(searchDTO);
        log.debug("REST Response: Found {} reservations", reservations.size());
        return ResponseEntity.ok(reservations);
    }

    @PostMapping("/validate")
    public ResponseEntity<Boolean> validateTimeslot(@RequestBody ValidateTimeslotDTO validateTimeslotDTO) {
        log.debug("REST Request to validate timeslot for Connector: {}", validateTimeslotDTO.getConnectorId());
        boolean isValid = reservationService.validateTimeslot(validateTimeslotDTO);
        return ResponseEntity.ok(isValid);
    }

    @PostMapping(value = "/validated-booking", headers = "X-Api-Version=2")
    public ResponseEntity<ReservationDTO> createValidatedBooking(@RequestBody CreateReservationDTO createReservationDTO) {
        log.info("REST Request (v2) to create validated booking for User: {}, Connector: {}",
                createReservationDTO.getUserId(), createReservationDTO.getConnectorId());

        ReservationDTO reservation = reservationService.createValidatedBooking(createReservationDTO);

        log.info("REST Response (v2): Created reservation ID: {}", reservation.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(reservation);
    }

    @GetMapping(value = "/user/{id}/eligibility", headers = "X-Api-Version=2")
    public ResponseEntity<Boolean> checkUserEligibility(@PathVariable Long id) {
        log.info("REST Request (v2) to check eligibility for User: {}", id);
        boolean isEligible = reservationService.checkUserEligibility(id);
        return ResponseEntity.ok(isEligible);
    }
}