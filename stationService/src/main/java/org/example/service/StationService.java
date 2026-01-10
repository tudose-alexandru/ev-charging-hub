package org.example.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.StationDomain;
import org.example.dto.StationAvailabilityDTO;
import org.example.dto.StationCreateDTO;
import org.example.dto.StationDTO;
import org.example.dto.StationUpdateDTO;
import org.example.entity.StationEntity;
import org.example.mapper.StationMapper;
import org.example.repository.StationRepository;
import org.example.service.interfaces.IStationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    private StationEntity findStationById(Long id) {
        return stationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Station not found with id: " + id));
    }
}