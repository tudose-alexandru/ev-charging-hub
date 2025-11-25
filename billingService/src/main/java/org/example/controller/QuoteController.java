package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.QuoteCreateDTO;
import org.example.dto.QuoteDTO;
import org.example.service.interfaces.IQuoteService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.math.BigDecimal;

@RestController
@RequestMapping("/quote")
@RequiredArgsConstructor
@Validated
public class QuoteController {

    private final IQuoteService quoteService;

    @PostMapping
    public ResponseEntity<QuoteDTO> quote(@RequestBody @Valid QuoteCreateDTO request) {
        BigDecimal total = quoteService.quote(
                request.connectorType(),
                request.hour(),
                request.kwh()
        );
        return ResponseEntity.ok(new QuoteDTO(total));
    }
}
