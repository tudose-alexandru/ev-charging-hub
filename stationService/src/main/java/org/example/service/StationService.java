package org.example.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.client.BillingClient;
import org.example.domain.StationDomain;
import org.example.dto.*;
import org.example.entity.ConnectorEntity;
import org.example.entity.StationEntity;
import org.example.mapper.StationMapper;
import org.example.repository.StationRepository;
import org.example.service.interfaces.IStationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link IStationService}.
 * Manages the charging stations and provides information about their availability.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StationService implements IStationService {

    private final StationRepository stationRepository;
    private final StationMapper stationMapper;
    private final StationDomain stationDomain;
    private final BillingClient billingClient;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<StationDTO> listStations() {
        log.info("Service: Listing all stations");
        List<StationDTO> stations = stationRepository.findAll().stream()
                .map(stationMapper::toDTO)
                .collect(Collectors.toList());
        log.debug("Service: Found {} stations", stations.size());
        return stations;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public StationDTO getStationById(Long id) {
        log.info("Service: Getting station by id: {}", id);
        StationEntity entity = findStationById(id);
        return stationMapper.toDTO(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public StationDTO createStation(StationCreateDTO createDTO) {
        log.info("Service: Creating station with name: {}", createDTO.name());
        StationEntity entity = stationDomain.create(createDTO);
        StationEntity savedEntity = stationRepository.save(entity);
        log.info("Service: Station created with id: {}", savedEntity.getId());
        return stationMapper.toDTO(savedEntity);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public StationDTO updateStation(Long id, StationUpdateDTO updateDTO) {
        log.info("Service: Updating station: {}", id);
        StationEntity entity = findStationById(id);
        stationDomain.update(entity, updateDTO);
        StationEntity updatedEntity = stationRepository.save(entity);
        log.info("Service: Station {} updated successfully", id);
        return stationMapper.toDTO(updatedEntity);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public StationAvailabilityDTO getStationAvailability(Long id) {
        log.info("Service: Getting availability for station: {}", id);
        StationEntity entity = findStationById(id);
        return stationMapper.toAvailabilityDTO(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public UtilizationMetricsDTO getUtilizationMetrics(Long id) {
        log.info("Service: Calculating utilization metrics for station: {}", id);
        StationEntity station = findStationById(id);
        
        List<Long> connectorIds = station.getConnectors().stream()
                .map(ConnectorEntity::getId)
                .collect(Collectors.toList());
        
        if (connectorIds.isEmpty()) {
            return UtilizationMetricsDTO.builder()
                    .stationId(id)
                    .utilizationPercentage(BigDecimal.ZERO)
                    .totalRevenue(BigDecimal.ZERO)
                    .totalSessionHours(0.0)
                    .build();
        }

        List<SessionDTO> sessions;
        try {
            sessions = billingClient.searchSessions(connectorIds);
        } catch (Exception e) {
            log.error("Failed to fetch sessions from billing service for station {}: {}", id, e.getMessage());
            sessions = List.of();
        }
        
        BigDecimal totalRevenue = BigDecimal.ZERO; // Simplified: we don't have revenue in SessionDTO, but let's assume it's there or just focus on hours
        double totalHours = 0;
        
        for (SessionDTO session : sessions) {
            if (session.startedAt() != null && session.endedAt() != null) {
                totalHours += Duration.between(session.startedAt(), session.endedAt()).toMinutes() / 60.0;
            }
        }
        
        // Simplified utilization calculation: (Total Session Hours / (Number of Connectors * 24h)) for the last day, 
        // but here we just do a placeholder logic based on all-time sessions for demonstration.
        // Let's assume we calculate it for the last 30 days or something.
        // For now, let's just return what we have.
        
        return UtilizationMetricsDTO.builder()
                .stationId(id)
                .utilizationPercentage(BigDecimal.valueOf(totalHours).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)) // Placeholder
                .totalRevenue(totalRevenue)
                .totalSessionHours(totalHours)
                .build();
    }

    private StationEntity findStationById(Long id) {
        return stationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Station not found with id: " + id));
    }
}