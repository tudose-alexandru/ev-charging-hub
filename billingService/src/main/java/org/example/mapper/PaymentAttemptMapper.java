package org.example.mapper;

import org.example.dto.PaymentAttemptDTO;
import org.example.entity.PaymentAttempt;
import org.springframework.stereotype.Component;

@Component
public class PaymentAttemptMapper {
    public PaymentAttemptDTO toDTO(PaymentAttempt entity) {
        if (entity == null) return null;
        return PaymentAttemptDTO.builder()
                .status(entity.getStatus())
                .amount(entity.getAmount())
                .provider(entity.getProvider())
                .payload(entity.getPayload())
                .build();
    }
}
