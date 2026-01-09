package org.example.mapper;

import org.example.dto.InvoiceDTO;
import org.example.entity.Invoice;
import org.example.entity.InvoiceLine;
import org.example.entity.enums.InvoiceStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class InvoiceMapperTest {

    @Mock
    private InvoiceLineMapper lineMapper;

    @InjectMocks
    private InvoiceMapper mapper;

    private Invoice invoice;

    @BeforeEach
    void setUp() {
        invoice = new Invoice();
        invoice.setAmount(new BigDecimal("10.00"));
        invoice.setCurrency("EUR");
        invoice.setStatus(InvoiceStatus.OPEN);
        invoice.setPaidAt(OffsetDateTime.now());
    }

    @Test
    void toDTO_ShouldMapBasicFields() {
        InvoiceDTO dto = mapper.toDTO(invoice);

        assertThat(dto).isNotNull();
        assertThat(dto.amount()).isEqualTo(new BigDecimal("10.00"));
        assertThat(dto.currency()).isEqualTo("EUR");
        assertThat(dto.status()).isEqualTo(InvoiceStatus.OPEN);
        assertThat(dto.endedAt()).isEqualTo(invoice.getPaidAt());
        assertThat(dto.lines()).isNull();
    }

    @Test
    void toDTOWithLines_ShouldMapBasicFieldsAndLines() {
        invoice.setLines(Collections.singletonList(new InvoiceLine()));
        
        InvoiceDTO dto = mapper.toDTOWithLines(invoice);

        assertThat(dto).isNotNull();
        assertThat(dto.amount()).isEqualTo(new BigDecimal("10.00"));
        assertThat(dto.lines()).hasSize(1);
        verify(lineMapper).toDTO(any(InvoiceLine.class));
    }

    @Test
    void toDTO_ShouldReturnNull_WhenEntityIsNull() {
        assertThat(mapper.toDTO(null)).isNull();
    }

    @Test
    void toDTOWithLines_ShouldReturnNull_WhenEntityIsNull() {
        assertThat(mapper.toDTOWithLines(null)).isNull();
    }
}
