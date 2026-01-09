package org.example.service;

import org.example.domain.PricingRuleDomain;
import org.example.entity.PricingRule;
import org.example.repository.PricingRuleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.EmptyResultDataAccessException;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PricingRuleServiceTest {

    @Mock
    private PricingRuleRepository repository;

    @Mock
    private PricingRuleDomain pricingRuleDomain;

    @InjectMocks
    private PricingRuleService service;

    @Test
    void create_ShouldSaveRule_WhenValid() {
        PricingRule rule = PricingRule.builder()
                .connectorType("AC")
                .hour((short) 10)
                .pricePerKwh(BigDecimal.TEN)
                .build();
        when(repository.save(rule)).thenReturn(rule);
        
        PricingRule result = service.create(rule);
        
        assertNotNull(result);
        verify(pricingRuleDomain).validate(eq("AC"), eq((short)10), eq(BigDecimal.TEN));
        verify(repository).save(rule);
    }

    @Test
    void update_ShouldUpdateAndSave_WhenExists() {
        PricingRule existing = new PricingRule();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        
        PricingRule result = service.update(1L, "AC", (short)10, BigDecimal.TEN);
        
        assertNotNull(result);
        verify(pricingRuleDomain).update(eq(existing), eq("AC"), eq((short)10), eq(BigDecimal.TEN));
        verify(repository).save(existing);
    }

    @Test
    void update_ShouldThrow_WhenNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.update(1L, "AC", (short)10, BigDecimal.TEN));
    }

    @Test
    void getPrice_ShouldReturnPrice_WhenFound() {
        PricingRule rule = PricingRule.builder().pricePerKwh(BigDecimal.TEN).build();
        when(repository.findByConnectorTypeAndHour("AC", (short)10)).thenReturn(Optional.of(rule));
        
        BigDecimal price = service.getPrice("AC", (short)10, null);
        
        assertEquals(new BigDecimal("10.00"), price);
    }

    @Test
    void getPrice_ShouldReturnZero_WhenNotFound() {
        when(repository.findByConnectorTypeAndHour("AC", (short)10)).thenReturn(Optional.empty());
        
        BigDecimal price = service.getPrice("AC", (short)10, null);
        
        assertEquals(new BigDecimal("0.00"), price);
    }

    @Test
    void getPrice_ShouldApplyConversion_ForRoRegion() {
        PricingRule rule = PricingRule.builder().pricePerKwh(BigDecimal.ONE).build();
        when(repository.findByConnectorTypeAndHour("AC", (short)10)).thenReturn(Optional.of(rule));

        BigDecimal price = service.getPrice("AC", (short)10, "ro");

        assertEquals(new BigDecimal("4.97"), price);
    }

    @Test
    void delete_ShouldCallRepository() {
        service.delete(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void delete_ShouldThrow_WhenRepositoryThrows() {
        doThrow(new EmptyResultDataAccessException(1)).when(repository).deleteById(1L);
        assertThrows(IllegalArgumentException.class, () -> service.delete(1L));
    }
}
