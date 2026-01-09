package org.example.mapper;

import org.example.dto.PaymentAttemptDTO;
import org.example.entity.PaymentAttempt;
import org.example.entity.enums.PaymentStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PaymentAttemptMapperTest {

    private final PaymentAttemptMapper mapper = new PaymentAttemptMapper();

    @Test
    void toDTO_ShouldMapEntityToDTO() {
        PaymentAttempt entity = new PaymentAttempt();
        entity.setStatus(PaymentStatus.SUCCESS);
        entity.setAmount(new BigDecimal("25.00"));
        entity.setProvider("STRIPE");
        entity.setPayload("{\"id\": \"pi_123\"}");

        PaymentAttemptDTO dto = mapper.toDTO(entity);

        assertThat(dto).isNotNull();
        assertThat(dto.status()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(dto.amount()).isEqualTo(new BigDecimal("25.00"));
        assertThat(dto.provider()).isEqualTo("STRIPE");
        assertThat(dto.payload()).isEqualTo("{\"id\": \"pi_123\"}");
    }

    @Test
    void toDTO_ShouldReturnNull_WhenEntityIsNull() {
        assertThat(mapper.toDTO(null)).isNull();
    }
}
