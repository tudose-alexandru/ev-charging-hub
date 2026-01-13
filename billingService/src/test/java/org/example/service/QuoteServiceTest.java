package org.example.service;

import org.example.service.interfaces.IPricingRuleService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyShort;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuoteServiceTest {

    @Mock
    private IPricingRuleService pricingRuleService;

    @InjectMocks
    private QuoteService quoteService;

    @Test
    void quote_ShouldCalculateCorrectTotal() {
        // Arrange
        String connectorType = "Type2";
        short hour = 14;
        BigDecimal kwh = new BigDecimal("25.5");
        String region = "ro";
        BigDecimal pricePerKwh = new BigDecimal("1.50");
        
        when(pricingRuleService.getPrice(connectorType, hour, region)).thenReturn(pricePerKwh);

        // Act
        BigDecimal result = quoteService.quote(connectorType, hour, kwh, region);

        // Assert
        BigDecimal expectedTotal = pricePerKwh.multiply(kwh).setScale(2, RoundingMode.HALF_UP);
        assertEquals(expectedTotal, result);
        verify(pricingRuleService).getPrice(connectorType, hour, region);
    }

    @Test
    void quote_ShouldReturnZero_WhenKwhIsNull() {
        // Arrange
        String connectorType = "CCS";
        short hour = 10;
        BigDecimal kwh = null;
        String region = "us";
        BigDecimal pricePerKwh = new BigDecimal("0.50");

        when(pricingRuleService.getPrice(connectorType, hour, region)).thenReturn(pricePerKwh);

        // Act
        BigDecimal result = quoteService.quote(connectorType, hour, kwh, region);

        // Assert
        assertEquals(new BigDecimal("0.00"), result);
        verify(pricingRuleService).getPrice(connectorType, hour, region);
    }

    @Test
    void quote_ShouldHandleZeroPricePerKwh() {
        // Arrange
        String connectorType = "CHADEMO";
        short hour = 3;
        BigDecimal kwh = new BigDecimal("10.0");
        String region = "gb";
        
        when(pricingRuleService.getPrice(anyString(), anyShort(), any())).thenReturn(BigDecimal.ZERO);

        // Act
        BigDecimal result = quoteService.quote(connectorType, hour, kwh, region);

        // Assert
        assertEquals(new BigDecimal("0.00"), result);
    }
}
