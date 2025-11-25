package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.service.interfaces.IPricingRuleService;
import org.example.service.interfaces.IQuoteService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class QuoteService implements IQuoteService {

    private final IPricingRuleService pricingRuleService;

    @Override
    public BigDecimal quote(String connectorType, short hour, BigDecimal kwh) {
        BigDecimal pricePerKwh = pricingRuleService.getPrice(connectorType, hour);
        return pricePerKwh
                .multiply(kwh != null ? kwh : BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
