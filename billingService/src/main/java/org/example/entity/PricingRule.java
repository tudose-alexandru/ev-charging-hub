package org.example.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Builder
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "pricing_rule")
@NamedStoredProcedureQuery(
    name = "PricingRule.findByConnectorTypeAndHour",
    procedureName = "get_pricing_rule",
    resultClasses = PricingRule.class,
    parameters = {
        @StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "p_connector_type"),
        @StoredProcedureParameter(mode = ParameterMode.IN, type = Short.class, name = "p_hour")
    }
)
public class PricingRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "connector_type")
    private String connectorType;

    @Column(name = "hour")
    private Short hour;

    @Column(name = "price_per_kwh")
    private BigDecimal pricePerKwh;
}
