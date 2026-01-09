package org.example.mapper;

import org.example.dto.InvoiceLineDTO;
import org.example.entity.InvoiceLine;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class InvoiceLineMapperTest {

    private final InvoiceLineMapper mapper = new InvoiceLineMapper();

    @Test
    void toDTO_ShouldMapEntityToDTO() {
        InvoiceLine entity = new InvoiceLine();
        entity.setHour((short) 10);
        entity.setKwh(new BigDecimal("15.5"));
        entity.setPricePerKwh(new BigDecimal("0.5"));
        entity.setLineAmount(new BigDecimal("7.75"));

        InvoiceLineDTO dto = mapper.toDTO(entity);

        assertThat(dto).isNotNull();
        assertThat(dto.hour()).isEqualTo((short) 10);
        assertThat(dto.kwh()).isEqualTo(new BigDecimal("15.5"));
        assertThat(dto.pricePerKwh()).isEqualTo(new BigDecimal("0.5"));
        assertThat(dto.lineAmount()).isEqualTo(new BigDecimal("7.75"));
    }

    @Test
    void toDTO_ShouldReturnNull_WhenEntityIsNull() {
        assertThat(mapper.toDTO(null)).isNull();
    }
}
