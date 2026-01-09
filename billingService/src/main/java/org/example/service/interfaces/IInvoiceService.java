package org.example.service.interfaces;

import org.example.entity.Invoice;
import org.example.entity.Session;

import java.util.List;

/**
 * Service interface for billing operations.
 * Handles the generation, retrieval, and cancellation of invoices based on charging sessions.
 *
 * @author Andrei Priboi
 * @version 1.0
 */
public interface IInvoiceService {

    /**
     * Generates a new invoice based on the data from a completed session.
     * Calculates the total cost using the session's energy consumption and applicable pricing.
     *
     * @param session the completed charging session
     * @param region the client region from X-Client-Region header
     * @return the generated invoice entity
     */
    Invoice createFromSession(Session session, String region);

    /**
     * Retrieves all invoices present in the system.
     *
     * @return a list of all invoices
     */
    List<Invoice> list();

    /**
     * Retrieves a specific invoice by its unique identifier.
     *
     * @param id the unique identifier of the invoice
     * @return the invoice entity, or null if not found
     */
    Invoice getById(Long id);

    /**
     * Cancels an existing invoice.
     * Typically used for billing corrections or disputed charges.
     *
     * @param id the unique identifier of the invoice to cancel
     * @return the updated invoice entity with CANCELLED status
     * @throws IllegalArgumentException if the invoice ID is not found
     */
    Invoice cancel(Long id);
}
