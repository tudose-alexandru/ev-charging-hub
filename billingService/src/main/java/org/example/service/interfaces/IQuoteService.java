package org.example.service.interfaces;

import java.math.BigDecimal;

/**
 * Service interface for cost estimation.
 * Provides a way to calculate expected costs before or during a session.
 *
 * @author Andrei Priboi
 * @version 1.0
 */
public interface IQuoteService {

    /**
     * Calculates an estimated cost for a given energy amount.
     *
     * @param connectorType the type of charging connector
     * @param hour          the hour for which the quote is requested
     * @param kwh           the amount of energy to be quoted
     * @return the total estimated price
     */
    BigDecimal quote(String connectorType, short hour, BigDecimal kwh);
}
