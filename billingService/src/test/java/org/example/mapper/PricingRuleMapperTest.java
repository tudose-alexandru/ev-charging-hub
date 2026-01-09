package org.example.mapper;

import org.example.dto.PricingRuleCreateDTO;
import org.example.dto.PricingRuleDTO;
import org.example.entity.PricingRule;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PricingRuleMapperTest {

    private final PricingRuleMapper mapper = new PricingRuleMapper();

    @Test
    void toDTO_ShouldMapEntityToDTO() {
        PricingRule entity = new PricingRule();
        entity.setConnectorType("TYPE_2");
        entity.setHour((short) 14);
        entity.setPricePerKwh(new BigDecimal("0.45"));

        PricingRuleDTO dto = mapper.toDTO(entity);

        assertThat(dto).isNotNull();
        assertThat(dto.connectorType()).isEqualTo("TYPE_2");
        assertThat(dto.hour()).isEqualTo((short) 14);
        assertThat(dto.pricePerKwh()).isEqualTo(new BigDecimal("0.45"));
    }

    @Test
    void toEntity_ShouldMapDTOToEntity() {
        PricingRuleCreateDTO dto = new PricingRuleCreateDTO("DC", (short) 20, new BigDecimal("0.60"));

        PricingRule entity = mapper.toEntity(dto);

        assertThat(entity).isNotNull();
        assertThat(entity.getConnectorType()).isEqualTo("DC");
        assertThat(entity.getHour()).isEqualTo((short) 20);
        assertThat(entity.getPricePerKwh()).isEqualTo(new BigDecimal("0.60"));
    }

    @Test
    void toDTO_ShouldReturnNull_WhenEntityIsNull() {
        assertThat(mapper.toDTO(null)).isNull();
    }

    @Test
    void toEntity_ShouldReturnNull_WhenDtoIsNull() {
        assertThat(mapper.toEntity(null)).isNull();
    }
}
