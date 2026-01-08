package org.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.PricingRuleDomain;
import org.example.entity.PricingRule;
import org.example.repository.PricingRuleRepository;
import org.example.service.interfaces.IPricingRuleService;
import org.springframework.stereotype.Service;
import org.springframework.dao.EmptyResultDataAccessException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Implementation of {@link IPricingRuleService}.
 * Handles the persistence and retrieval of pricing rules.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PricingRuleService implements IPricingRuleService {

    private final PricingRuleRepository repository;
    private final PricingRuleDomain pricingRuleDomain;

    /**
     * {@inheritDoc}
     */
    @Override
    public PricingRule create(PricingRule rule) {
        log.info("Creating pricing rule for connector: {}, hour: {}", rule.getConnectorType(), rule.getHour());
        pricingRuleDomain.validate(rule.getConnectorType(), rule.getHour(), rule.getPricePerKwh());
        return repository.save(rule);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PricingRule update(Long id, String connectorType, short hour, BigDecimal pricePerKwh) {
        log.info("Updating pricing rule ID: {}", id);
        PricingRule existing = repository.findById(id)
                .orElseThrow(() -> {
                    log.error("Pricing rule not found with id: {}", id);
                    return new IllegalArgumentException("Pricing rule not found with id: " + id);
                });
        
        pricingRuleDomain.update(existing, connectorType, hour, pricePerKwh);
        
        return repository.save(existing);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BigDecimal getPrice(String connectorType, short hour) {
        log.debug("Fetching price for connector: {}, hour: {}", connectorType, hour);
        return repository
                .findByConnectorTypeAndHour(connectorType, hour)
                .map(PricingRule::getPricePerKwh)
                .orElse(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(Long id) {
        log.info("Deleting pricing rule ID: {}", id);
        try {
            repository.deleteById(id);
        } catch (EmptyResultDataAccessException e) {
            log.error("Failed to delete pricing rule ID: {}. Not found.", id);
            throw new IllegalArgumentException("Pricing rule not found with id: " + id);
        }
    }
}
