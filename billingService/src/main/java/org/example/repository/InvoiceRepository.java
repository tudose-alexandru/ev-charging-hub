package org.example.repository;

import org.example.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    @Procedure(name = "Invoice.sumRevenueByConnectorIds")
    BigDecimal sumRevenueByConnectorIds(@Param("p_connector_ids") List<Long> connectorIds);
}
