package org.example.repository;

import org.example.entity.PricingRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PricingRuleRepository extends JpaRepository<PricingRule, Long> {

    @Query(value = "SELECT * FROM get_pricing_rule(:p_connector_type, :p_hour)", nativeQuery = true)
    Optional<PricingRule> findByConnectorTypeAndHour(
        @Param("p_connector_type") String connectorType,
        @Param("p_hour") Short hour
    );
}
