package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.PricingRuleDomain;
import org.example.entity.PricingRule;
import org.example.repository.PricingRuleRepository;
import org.example.service.interfaces.IPricingRuleService;
import org.springframework.stereotype.Service;
import org.springframework.dao.EmptyResultDataAccessException;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class PricingRuleService implements IPricingRuleService {

    private final PricingRuleRepository repository;
    private final PricingRuleDomain pricingRuleDomain;

    @Override
    public PricingRule create(PricingRule rule) {
        pricingRuleDomain.validate(rule.getConnectorType(), rule.getHour(), rule.getPricePerKwh());
        return repository.save(rule);
    }

    @Override
    public PricingRule update(Long id, String connectorType, short hour, BigDecimal pricePerKwh) {
        PricingRule existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pricing rule not found with id: " + id));
        
        pricingRuleDomain.update(existing, connectorType, hour, pricePerKwh);
        
        return repository.save(existing);
    }

    @Override
    public BigDecimal getPrice(String connectorType, short hour) {
        return repository
                .findByConnectorTypeAndHour(connectorType, hour)
                .map(PricingRule::getPricePerKwh)
                .orElse(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public void delete(Long id) {
        try {
            repository.deleteById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new IllegalArgumentException("Pricing rule not found with id: " + id);
        }
    }
}
