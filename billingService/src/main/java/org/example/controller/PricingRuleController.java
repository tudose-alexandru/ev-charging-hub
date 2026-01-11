package org.example.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.PricingRuleCreateDTO;
import org.example.dto.PricingRuleDTO;
import org.example.mapper.PricingRuleMapper;
import org.example.service.PricingRuleService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/pricing-rules")
@RequiredArgsConstructor
@Validated
@Slf4j
public class PricingRuleController {

    private final PricingRuleService pricingRuleService;
    private final PricingRuleMapper pricingRuleMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PricingRuleDTO create(@RequestBody @Valid PricingRuleCreateDTO request) {
        log.info("REST request to create pricing rule: {}", request);
        var rule = pricingRuleMapper.toEntity(request);
        var saved = pricingRuleService.create(rule);
        return pricingRuleMapper.toDTO(saved);
    }

    @PutMapping("/{id}")
    public PricingRuleDTO update(@PathVariable Long id, @RequestBody @Valid PricingRuleCreateDTO request) {
        log.info("REST request to update pricing rule ID: {} with: {}", id, request);
        var updated = pricingRuleService.update(
                id,
                request.connectorType(),
                request.hour(),
                request.pricePerKwh()
        );
        return pricingRuleMapper.toDTO(updated);
    }

    @PatchMapping("/{id}")
    public PricingRuleDTO patch(@PathVariable Long id, @RequestBody @Valid PricingRuleCreateDTO request) {
        log.info("REST request to patch pricing rule ID: {} with: {}", id, request);
        var updated = pricingRuleService.update(
                id,
                request.connectorType(),
                request.hour(),
                request.pricePerKwh()
        );
        return pricingRuleMapper.toDTO(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        log.info("REST request to delete pricing rule ID: {}", id);
        pricingRuleService.delete(id);
    }
}
