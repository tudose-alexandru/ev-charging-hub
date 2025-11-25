package org.example.mapper;

import org.example.dto.InvoiceDTO;
import org.example.dto.InvoiceLineDTO;
import org.example.entity.Invoice;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class InvoiceMapper {

    private final InvoiceLineMapper lineMapper;

    public InvoiceMapper(InvoiceLineMapper lineMapper) {
        this.lineMapper = lineMapper;
    }

    public InvoiceDTO toDTO(Invoice entity) {
        if (entity == null) return null;
        return InvoiceDTO.builder()
                .amount(entity.getAmount())
                .currency(entity.getCurrency())
                .status(entity.getStatus())
                .endedAt(entity.getPaidAt())
                .lines(null)
                .build();
    }

    public InvoiceDTO toDTOWithLines(Invoice entity) {
        if (entity == null) return null;
        List<InvoiceLineDTO> lines = entity.getLines() == null ? null : entity.getLines()
                .stream()
                .map(lineMapper::toDTO)
                .collect(Collectors.toList());
        return InvoiceDTO.builder()
                .amount(entity.getAmount())
                .currency(entity.getCurrency())
                .status(entity.getStatus())
                .endedAt(entity.getPaidAt())
                .lines(lines)
                .build();
    }
}
