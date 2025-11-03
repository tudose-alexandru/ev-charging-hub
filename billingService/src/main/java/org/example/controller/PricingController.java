package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.entity.PricingRule;
import org.example.service.PricingRuleService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/pricing-rules")
@RequiredArgsConstructor
public class PricingController {

    private final PricingRuleService pricingRuleService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PricingRule create(@RequestBody CreatePricingRuleRequest request) {
        PricingRule rule = new PricingRule();
        rule.setConnectorType(request.connectorType());
        rule.setHour(request.hour());
        rule.setPricePerKwh(request.pricePerKwh());
        return pricingRuleService.create(rule);
    }

    @PutMapping("/{id}")
    public PricingRule update(@PathVariable Long id, @RequestBody UpdatePricingRuleRequest request) {
        return pricingRuleService.update(
                id,
                request.connectorType(),
                request.hour(),
                request.pricePerKwh()
        );
    }

    @PatchMapping("/{id}")
    public PricingRule patch(@PathVariable Long id, @RequestBody UpdatePricingRuleRequest request) {
        return pricingRuleService.update(
                id,
                request.connectorType(),
                request.hour(),
                request.pricePerKwh()
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        pricingRuleService.delete(id);
    }

    public record CreatePricingRuleRequest(
            String connectorType,
            short hour,
            BigDecimal pricePerKwh
    ) {}

    public record UpdatePricingRuleRequest(
            String connectorType,
            short hour,
            BigDecimal pricePerKwh
    ) {}
}
