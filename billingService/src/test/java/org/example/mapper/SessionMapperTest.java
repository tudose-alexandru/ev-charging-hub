package org.example.mapper;

import org.example.dto.SessionCreateDTO;
import org.example.dto.SessionDTO;
import org.example.entity.Session;
import org.example.entity.enums.SessionStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class SessionMapperTest {

    private final SessionMapper mapper = new SessionMapper();

    @Test
    void toDTO_ShouldMapEntityToDTO() {
        Session entity = new Session();
        entity.setReservationId(100L);
        entity.setConnectorId(1L);
        entity.setKwh(new BigDecimal("20.5"));
        entity.setStartedAt(OffsetDateTime.now().minusHours(1));
        entity.setEndedAt(OffsetDateTime.now());
        entity.setStatus(SessionStatus.CLOSED);

        SessionDTO dto = mapper.toDTO(entity);

        assertThat(dto).isNotNull();
        assertThat(dto.reservationId()).isEqualTo(100L);
        assertThat(dto.connectorId()).isEqualTo(1L);
        assertThat(dto.kwh()).isEqualTo(new BigDecimal("20.5"));
        assertThat(dto.startedAt()).isEqualTo(entity.getStartedAt());
        assertThat(dto.endedAt()).isEqualTo(entity.getEndedAt());
        assertThat(dto.status()).isEqualTo(SessionStatus.CLOSED);
    }

    @Test
    void toEntity_ShouldMapDTOToEntity() {
        SessionCreateDTO dto = new SessionCreateDTO(100L, 1L);

        Session entity = mapper.toEntity(dto);

        assertThat(entity).isNotNull();
        assertThat(entity.getReservationId()).isEqualTo(100L);
        assertThat(entity.getConnectorId()).isEqualTo(1L);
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
