package org.example.mapper;

import org.example.dto.PricingRuleCreateDTO;
import org.example.dto.PricingRuleDTO;
import org.example.entity.PricingRule;
import org.springframework.stereotype.Component;

@Component
public class PricingRuleMapper {

    public PricingRuleDTO toDTO(PricingRule entity) {
        if (entity == null) return null;
        return PricingRuleDTO.builder()
                .id(entity.getId())
                .connectorType(entity.getConnectorType())
                .hour(entity.getHour())
                .pricePerKwh(entity.getPricePerKwh())
                .build();
    }

    public PricingRule toEntity(PricingRuleCreateDTO dto) {
        if (dto == null) return null;
        PricingRule entity = new PricingRule();
        entity.setConnectorType(dto.connectorType());
        entity.setHour(dto.hour());
        entity.setPricePerKwh(dto.pricePerKwh());
        return entity;
    }
}
