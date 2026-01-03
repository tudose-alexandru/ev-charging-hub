package org.example.service.interfaces;

import org.example.entity.Invoice;
import org.example.entity.Session;

import java.util.List;

public interface IInvoiceService {
    Invoice createFromSession(Session session);
    List<Invoice> list();
    Invoice getById(Long id);
    Invoice cancel(Long id);
}
