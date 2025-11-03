package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.SessionCloseDTO;
import org.example.dto.SessionCreateDTO;
import org.example.entity.Session;
import org.example.service.interfaces.IInvoiceService;
import org.example.service.interfaces.ISessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;

@RestController
@RequestMapping("/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final ISessionService sessionService;
    private final IInvoiceService invoiceService;

    @PostMapping("/open")
    public ResponseEntity<Session> openSession(@RequestBody SessionCreateDTO request) {
        Session s = new Session();
        s.setReservationId(request.reservationId());
        s.setConnectorId(request.connectorId());
        s.setStartedAt(OffsetDateTime.now());

        Session saved = sessionService.openSession(s);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/close")
    public ResponseEntity<?> closeAndBill(@RequestBody SessionCloseDTO request) {
        Session closed = sessionService.closeSession(
                request.id(),
                request.kwh(),
                request.endedAt()
        );

        var invoice = invoiceService.createFromSession(closed);

        return ResponseEntity.ok(invoice);
    }
}
