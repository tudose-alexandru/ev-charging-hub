package org.example.controller;

import lombok.RequiredArgsConstructor;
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
public class ReservationHoldController {

    private final ReservationHoldService reservationHoldService;

    @PostMapping
    public ResponseEntity<ReservationHoldDTO> createHold(@RequestBody CreateReservationHoldDTO createReservationHoldDTO) {
        ReservationHoldDTO hold = reservationHoldService.createHold(createReservationHoldDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(hold);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> releaseHold(@PathVariable Long id) {
        reservationHoldService.releaseHold(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationHoldDTO> getHold(@PathVariable Long id) {
        ReservationHoldDTO hold = reservationHoldService.getHold(id);
        return ResponseEntity.ok(hold);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReservationHoldDTO>> getHoldsByUser(@PathVariable Long userId) {
        List<ReservationHoldDTO> holds = reservationHoldService.getHoldsByUser(userId);
        return ResponseEntity.ok(holds);
    }

    @PostMapping("/cleanup")
    public ResponseEntity<Void> cleanupExpiredHolds() {
        reservationHoldService.cleanupExpiredHolds();
        return ResponseEntity.ok().build();
    }
}