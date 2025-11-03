package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.entity.Session;
import org.example.service.interfaces.IInvoiceService;
import org.example.service.interfaces.IOutboxService;
import org.example.service.interfaces.ISessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@RestController
@RequestMapping("/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final ISessionService sessionService;
    private final IInvoiceService invoiceService;
    private final IOutboxService outboxService;

    @PostMapping("/open")
    public ResponseEntity<Session> openSession(@RequestBody OpenSessionRequest request) {
        Session s = new Session();
        s.setReservationId(request.reservationId());
        s.setConnectorId(request.connectorId());
        s.setStartedAt(request.startedAt() != null ? request.startedAt() : OffsetDateTime.now());

        Session saved = sessionService.openSession(s);
        return ResponseEntity.ok(saved);
    }

    // în document scria "CloseSessionAndBill", deci facturăm aici
    @PostMapping("/close")
    public ResponseEntity<?> closeAndBill(@RequestBody CloseSessionRequest request) {
        Session closed = sessionService.closeSession(
                request.sessionId(),
                request.kwh(),
                request.endedAt()
        );

        var invoice = invoiceService.createFromSession(closed);

        // emit eveniment în outbox (minimal)
        outboxService.saveEvent("INVOICE_CREATED", invoice.getId().toString());

        return ResponseEntity.ok(invoice);
    }

    // DTO-uri simple în același fișier (Java 17+)
    public record OpenSessionRequest(
            Long reservationId,
            Long connectorId,
            OffsetDateTime startedAt
    ) {}

    public record CloseSessionRequest(
            Long sessionId,
            BigDecimal kwh,
            OffsetDateTime endedAt
    ) {}
}
