package org.example.service.interfaces;

import org.example.entity.PaymentAttempt;

import java.math.BigDecimal;

/**
 * Service interface for processing payments.
 * Connects the internal billing system with external payment providers.
 *
 * @author Andrei Priboi
 * @version 1.0
 */
public interface IPaymentService {

    /**
     * Processes a payment for a specific invoice.
     * Records the attempt and interacts with the provider's API.
     *
     * @param invoiceId the identifier of the invoice being paid
     * @param amount    the amount of money to charge
     * @param provider  the payment gateway provider name (e.g., "Stripe", "PayPal")
     * @param payload   additional provider-specific data (e.g., tokens or metadata)
     * @return the result of the payment attempt
     */
    PaymentAttempt payInvoice(Long invoiceId, BigDecimal amount, String provider, String payload);
}
