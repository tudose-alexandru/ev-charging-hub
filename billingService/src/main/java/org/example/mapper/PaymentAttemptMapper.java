package org.example.mapper;

import org.example.dto.PaymentAttemptDTO;
import org.example.entity.PaymentAttempt;
import org.springframework.stereotype.Component;

@Component
public class PaymentAttemptMapper {

    public PaymentAttemptDTO toDTO(PaymentAttempt entity) {
        if (entity == null) return null;
        return PaymentAttemptDTO.builder()
                .id(entity.getId())
                .invoiceId(entity.getInvoiceId())
                .status(entity.getStatus())
                .amount(entity.getAmount())
                .provider(entity.getProvider())
                .payload(entity.getPayload())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
