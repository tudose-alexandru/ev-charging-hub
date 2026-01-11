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

    @Query(value = "SELECT sum_revenue_by_connector_ids(cast(:p_connector_ids as bigint[]))", nativeQuery = true)
    BigDecimal sumRevenueByConnectorIds(@Param("p_connector_ids") Long[] connectorIds);
}
