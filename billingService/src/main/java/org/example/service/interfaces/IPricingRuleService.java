package org.example.service.interfaces;

import org.example.entity.PricingRule;

import java.math.BigDecimal;

/**
 * Service interface for managing pricing logic.
 * Defines the cost per kilowatt-hour based on connector types and time of day.
 *
 * @author Andrei Priboi
 * @version 2.0
 */
public interface IPricingRuleService {

    /**
     * Creates a new pricing rule.
     *
     * @param rule the pricing rule configuration to persist
     * @return the saved pricing rule entity
     */
    PricingRule create(PricingRule rule);

    /**
     * Updates an existing pricing rule's parameters.
     *
     * @param id            the unique identifier of the rule to update
     * @param connectorType the type of charging connector (e.g., CCS, CHAdeMO)
     * @param hour          the specific hour of the day (0-23) the rule applies to
     * @param pricePerKwh   the cost in decimal format per unit of energy
     * @return the updated pricing rule entity
     */
    PricingRule update(Long id, String connectorType, short hour, BigDecimal pricePerKwh);

    /**
     * Retrieves the applicable price for a specific connector, time, and region.
     *
     * @param connectorType the type of charging connector
     * @param hour          the hour of the day
     * @param region        the client region for currency conversion
     * @return the price per kWh as a BigDecimal
     */
    BigDecimal getPrice(String connectorType, short hour, String region);

    /**
     * Removes a pricing rule from the system.
     *
     * @param id the unique identifier of the rule to delete
     */
    void delete(Long id);
}
