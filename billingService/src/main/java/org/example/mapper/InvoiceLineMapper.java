package org.example.mapper;

import org.example.dto.InvoiceLineDTO;
import org.example.entity.InvoiceLine;
import org.springframework.stereotype.Component;

@Component
public class InvoiceLineMapper {

    public InvoiceLineDTO toDTO(InvoiceLine entity) {
        if (entity == null) return null;
        return InvoiceLineDTO.builder()
                .id(entity.getId())
                .invoiceId(entity.getInvoiceId())
                .hour(entity.getHour())
                .kwh(entity.getKwh())
                .pricePerKwh(entity.getPricePerKwh())
                .lineAmount(entity.getLineAmount())
                .build();
    }
}
