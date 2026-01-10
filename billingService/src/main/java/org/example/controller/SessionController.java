package org.example.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.InvoiceDTO;
import org.example.dto.SessionCloseDTO;
import org.example.dto.SessionCreateDTO;
import org.example.dto.SessionDTO;
import org.example.entity.Session;
import org.example.mapper.InvoiceMapper;
import org.example.mapper.SessionMapper;
import org.example.service.interfaces.IInvoiceService;
import org.example.service.interfaces.ISessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/sessions")
@RequiredArgsConstructor
@Validated
@Slf4j
public class SessionController {

    private final ISessionService sessionService;
    private final IInvoiceService invoiceService;
    private final SessionMapper sessionMapper;
    private final InvoiceMapper invoiceMapper;

    @PostMapping("/open")
    public ResponseEntity<SessionDTO> openSession(@RequestBody @Valid SessionCreateDTO request) {
        log.info("REST request to open session: {}", request);
        Session s = sessionMapper.toEntity(request);
        Session saved = sessionService.openSession(s);
        return ResponseEntity.ok(sessionMapper.toDTO(saved));
    }

    @PostMapping(value = "/initialize-from-reservation/{reservationId}", headers = "X-Api-Version=2")
    public ResponseEntity<SessionDTO> initializeFromReservation(@PathVariable Long reservationId) {
        log.info("REST request to initialize session from reservation ID: {}", reservationId);
        Session saved = sessionService.initializeFromReservation(reservationId);
        return ResponseEntity.ok(sessionMapper.toDTO(saved));
    }

    @PostMapping("/{id}/close")
    public ResponseEntity<InvoiceDTO> closeAndBill(
            @PathVariable("id") Long id,
            @RequestBody @Valid SessionCloseDTO request,
            @RequestHeader(value = "X-Client-Region", required = false) String region
    ) {
        log.info("REST request to close session ID: {} with request: {} and region: {}", id, request, region);
        Session closed = sessionService.closeSession(
                id,
                request.kwh(),
                request.endedAt()
        );

        var invoice = invoiceService.createFromSession(closed, region);
        return ResponseEntity.ok(invoiceMapper.toDTO(invoice));
    }
}
