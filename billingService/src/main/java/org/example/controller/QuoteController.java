package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.service.interfaces.IQuoteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/quote")
@RequiredArgsConstructor
public class QuoteController {

    private final IQuoteService quoteService;

    @PostMapping
    public ResponseEntity<QuoteResponse> quote(@RequestBody QuoteRequest request) {
        BigDecimal total = quoteService.quote(
                request.connectorType(),
                request.hour(),
                request.kwh()
        );
        return ResponseEntity.ok(new QuoteResponse(total));
    }

    public record QuoteRequest(
            String connectorType,
            short hour,
            BigDecimal kwh
    ) {}

    public record QuoteResponse(
            BigDecimal amount
    ) {}
}
