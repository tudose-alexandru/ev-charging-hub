package org.example.repository;

import org.example.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    @Query("SELECT SUM(i.amount) FROM Invoice i WHERE i.sessionId IN " +
           "(SELECT s.id FROM Session s WHERE s.connectorId IN :connectorIds) " +
           "AND i.status = 'PAID'")
    BigDecimal sumRevenueByConnectorIds(@Param("connectorIds") List<Long> connectorIds);
}
