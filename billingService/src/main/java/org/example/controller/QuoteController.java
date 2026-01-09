package org.example.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class QuoteController {

    private final IQuoteService quoteService;

    @PostMapping
    public ResponseEntity<QuoteDTO> quote(
            @RequestBody @Valid QuoteCreateDTO request,
            @RequestHeader(value = "X-Client-Region", required = false) String region
    ) {
        log.info("REST request to get quote for request: {} and region: {}", request, region);
        BigDecimal total = quoteService.quote(
                request.connectorType(),
                request.hour(),
                request.kwh(),
                region
        );
        return ResponseEntity.ok(new QuoteDTO(total));
    }
}
