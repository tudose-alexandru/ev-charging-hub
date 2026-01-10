package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.QuoteCreateDTO;
import org.example.dto.QuoteDTO;
import org.example.service.interfaces.IQuoteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyShort;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(QuoteController.class)
@AutoConfigureMockMvc(addFilters = false)
@org.springframework.test.context.ActiveProfiles("test")
class QuoteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IQuoteService quoteService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void quote_ShouldReturnQuoteDTO() throws Exception {
        QuoteCreateDTO request = new QuoteCreateDTO("TYPE_2", (short) 10, new BigDecimal("15.5"));
        BigDecimal expectedTotal = new BigDecimal("7.75");

        when(quoteService.quote(anyString(), anyShort(), any(BigDecimal.class), any())).thenReturn(expectedTotal);

        mockMvc.perform(post("/quote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(7.75));
    }
}
