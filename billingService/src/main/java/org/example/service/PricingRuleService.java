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
    public BigDecimal getPrice(String connectorType, short hour, String region) {
        log.debug("Fetching price for connector: {}, hour: {}, region: {}", connectorType, hour, region);
        BigDecimal pricePerKwh = repository
                .findByConnectorTypeAndHour(connectorType, hour)
                .map(PricingRule::getPricePerKwh)
                .orElse(BigDecimal.ZERO);

        BigDecimal rate = BigDecimal.ONE;

        if (region != null) {
            rate = switch (region.toLowerCase()) {
                case "ro-ro", "ro" -> new BigDecimal("4.97"); // Placeholder: 1 EUR = 4.97 RON
                case "en-us", "us" -> new BigDecimal("1.09"); // Placeholder: 1 EUR = 1.09 USD
                case "en-gb", "gb" -> new BigDecimal("0.83"); // Placeholder: 1 EUR = 0.83 GBP
                default -> BigDecimal.ONE;
            };
        }

        return pricePerKwh.multiply(rate).setScale(2, RoundingMode.HALF_UP);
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
