package org.example.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Builder
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "invoice_line")
public class InvoiceLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @Column(name = "hour")
    private Short hour;

    @Column(name = "kwh")
    private BigDecimal kwh;

    @Column(name = "price_per_kwh")
    private BigDecimal pricePerKwh;

    @Column(name = "line_amount")
    private BigDecimal lineAmount;
}
