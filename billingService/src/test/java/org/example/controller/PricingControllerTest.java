package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.PricingRuleCreateDTO;
import org.example.dto.PricingRuleDTO;
import org.example.entity.PricingRule;
import org.example.mapper.PricingRuleMapper;
import org.example.service.PricingRuleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PricingRuleController.class)
@AutoConfigureMockMvc(addFilters = false)
@org.springframework.test.context.ActiveProfiles("test")
class PricingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PricingRuleService pricingRuleService;

    @MockBean
    private PricingRuleMapper pricingRuleMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void create_ShouldReturnCreated() throws Exception {
        PricingRuleCreateDTO request = new PricingRuleCreateDTO("AC", (short) 10, new BigDecimal("0.30"));
        PricingRule rule = new PricingRule();
        PricingRuleDTO responseDTO = PricingRuleDTO.builder().connectorType("AC").build();

        when(pricingRuleMapper.toEntity(any())).thenReturn(rule);
        when(pricingRuleService.create(any())).thenReturn(rule);
        when(pricingRuleMapper.toDTO(any())).thenReturn(responseDTO);

        mockMvc.perform(post("/pricing-rules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.connectorType").value("AC"));
    }

    @Test
    void update_ShouldReturnUpdated() throws Exception {
        Long id = 1L;
        PricingRuleCreateDTO request = new PricingRuleCreateDTO("DC", (short) 12, new BigDecimal("0.50"));
        PricingRule rule = new PricingRule();
        PricingRuleDTO responseDTO = PricingRuleDTO.builder().connectorType("DC").build();

        when(pricingRuleService.update(eq(id), any(), anyShort(), any())).thenReturn(rule);
        when(pricingRuleMapper.toDTO(any())).thenReturn(responseDTO);

        mockMvc.perform(put("/pricing-rules/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.connectorType").value("DC"));
    }

    @Test
    void delete_ShouldReturnNoContent() throws Exception {
        Long id = 1L;

        mockMvc.perform(delete("/pricing-rules/{id}", id))
                .andExpect(status().isNoContent());

        verify(pricingRuleService).delete(id);
    }
}
