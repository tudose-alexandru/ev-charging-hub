package org.example.controller;

import lombok.RequiredArgsConstructor;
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
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ReservationDTO> createReservation(@RequestBody CreateReservationDTO createReservationDTO) {
        ReservationDTO reservation = reservationService.createReservation(createReservationDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(reservation);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationDTO> getReservation(@PathVariable Long id) {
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

        SearchReservationsDTO searchDTO = SearchReservationsDTO.builder()
                .userId(userId)
                .connectorId(connectorId)
                .status(status)
                .startDate(startDate)
                .endDate(endDate)
                .build();

        List<ReservationDTO> reservations = reservationService.searchReservations(searchDTO);
        return ResponseEntity.ok(reservations);
    }

    @PostMapping("/validate")
    public ResponseEntity<Boolean> validateTimeslot(@RequestBody ValidateTimeslotDTO validateTimeslotDTO) {
        boolean isValid = reservationService.validateTimeslot(validateTimeslotDTO);
        return ResponseEntity.ok(isValid);
    }
}