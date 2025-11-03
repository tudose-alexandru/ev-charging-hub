package org.example.mapper;

import org.example.dto.InvoiceDTO;
import org.example.entity.Invoice;
import org.springframework.stereotype.Component;

@Component
public class InvoiceMapper {

    public InvoiceDTO toDTO(Invoice entity) {
        if (entity == null) return null;
        return InvoiceDTO.builder()
                .id(entity.getId())
                .sessionId(entity.getSessionId())
                .amount(entity.getAmount())
                .currency(entity.getCurrency())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .endedAt(entity.getPaidAt())
                .lines(null)
                .build();
    }
}
