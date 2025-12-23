package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.ReservationAuditDTO;
import org.example.service.interfaces.ReservationAuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationAuditController {

    private final ReservationAuditService reservationAuditService;

    @GetMapping("/{reservationId}/audit")
    public ResponseEntity<List<ReservationAuditDTO>> getAuditHistory(@PathVariable Long reservationId) {
        List<ReservationAuditDTO> auditHistory = reservationAuditService.getAuditHistory(reservationId);
        return ResponseEntity.ok(auditHistory);
    }
}