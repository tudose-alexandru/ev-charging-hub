package org.example.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.CreateReservationHoldDTO;
import org.example.dto.ReservationHoldDTO;
import org.example.service.interfaces.ReservationHoldService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservation-holds")
@RequiredArgsConstructor
@Slf4j
public class ReservationHoldController {

    private final ReservationHoldService reservationHoldService;

    @PostMapping
    public ResponseEntity<ReservationHoldDTO> createHold(@RequestBody CreateReservationHoldDTO request) {
        log.info("REST request to create hold: {}", request);
        ReservationHoldDTO hold = reservationHoldService.createHold(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(hold);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> releaseHold(@PathVariable Long id) {
        log.info("REST request to release hold ID: {}", id);
        reservationHoldService.releaseHold(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationHoldDTO> getHold(@PathVariable Long id) {
        log.info("REST request to get hold ID: {}", id);
        ReservationHoldDTO hold = reservationHoldService.getHold(id);
        return ResponseEntity.ok(hold);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReservationHoldDTO>> getHoldsByUser(@PathVariable Long userId) {
        log.info("REST request to get holds for User ID: {}", userId);
        List<ReservationHoldDTO> holds = reservationHoldService.getHoldsByUser(userId);
        return ResponseEntity.ok(holds);
    }

    @PostMapping("/cleanup")
    public ResponseEntity<Void> cleanupExpiredHolds() {
        log.info("REST request to trigger expired holds cleanup");
        reservationHoldService.cleanupExpiredHolds();
        return ResponseEntity.ok().build();
    }
}