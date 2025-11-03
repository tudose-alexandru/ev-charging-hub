package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.PricingRule;
import org.example.repository.PricingRuleRepository;
import org.example.service.interfaces.IPricingRuleService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PricingRuleService implements IPricingRuleService {

    private final PricingRuleRepository repository;

    @Override
    public PricingRule create(PricingRule rule) {
        return repository.save(rule);
    }

    @Override
    public PricingRule update(Long id, String connectorType, short hour, BigDecimal pricePerKwh) {
        PricingRule existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pricing rule not found with id: " + id));
        existing.setConnectorType(connectorType);
        existing.setHour(hour);
        existing.setPricePerKwh(pricePerKwh);
        return repository.save(existing);
    }

    @Override
    public BigDecimal getPrice(String connectorType, short hour) {
        PricingRule rule = repository
                .findByConnectorTypeAndHour(connectorType, hour)
                .orElseThrow(() ->
                        new IllegalArgumentException("Pricing rule not found for connectorType=" + connectorType + " and hour=" + hour));
        return rule.getPricePerKwh();
    }

    @Override
    public void delete(Long id) {
        // Use orElseThrow to align with the pattern used elsewhere
        repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pricing rule not found with id: " + id));
        repository.deleteById(id);
    }
}
