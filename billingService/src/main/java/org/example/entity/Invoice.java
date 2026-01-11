package org.example.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.entity.enums.InvoiceStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Builder
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "invoice")
@NamedStoredProcedureQuery(
    name = "Invoice.sumRevenueByConnectorIds",
    procedureName = "sum_revenue_by_connector_ids",
    parameters = {
        @StoredProcedureParameter(mode = ParameterMode.IN, type = Long[].class, name = "p_connector_ids"),
        @StoredProcedureParameter(mode = ParameterMode.OUT, type = BigDecimal.class, name = "p_total_revenue")
    }
)
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "amount")
    private BigDecimal amount;

    @Column(name = "currency")
    private String currency;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private InvoiceStatus status;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @Column(name = "paid_at")
    private OffsetDateTime paidAt;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceLine> lines = new ArrayList<>();

    @Version
    @Column(name = "version")
    private Long version;

    public void addLine(InvoiceLine line) {
        if (line == null) return;
        line.setInvoice(this);
        this.lines.add(line);
    }
}
