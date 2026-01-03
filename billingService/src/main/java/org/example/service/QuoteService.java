package org.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.service.interfaces.IPricingRuleService;
import org.example.service.interfaces.IQuoteService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
@Slf4j
public class QuoteService implements IQuoteService {

    private final IPricingRuleService pricingRuleService;

    @Override
    public BigDecimal quote(String connectorType, short hour, BigDecimal kwh) {
        log.debug("Generating quote for connector: {}, hour: {}, kWh: {}", connectorType, hour, kwh);
        BigDecimal pricePerKwh = pricingRuleService.getPrice(connectorType, hour);
        BigDecimal total = pricePerKwh
                .multiply(kwh != null ? kwh : BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
        log.debug("Generated quote total: {}", total);
        return total;
    }
}
