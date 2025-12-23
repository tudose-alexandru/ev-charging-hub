package org.example.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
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

@Service
@RequiredArgsConstructor
public class StationService implements IStationService {

    private final StationRepository stationRepository;
    private final StationMapper stationMapper;

    @Override
    @Transactional(readOnly = true)
    public List<StationDTO> listStations() {
        return stationRepository.findAll().stream()
                .map(stationMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public StationDTO getStationById(Long id) {
        StationEntity entity = findStationById(id);
        return stationMapper.toDTO(entity);
    }

    @Override
    @Transactional
    public StationDTO createStation(StationCreateDTO createDTO) {
        StationEntity entity = stationMapper.toEntity(createDTO);
        StationEntity savedEntity = stationRepository.save(entity);
        return stationMapper.toDTO(savedEntity);
    }

    @Override
    @Transactional
    public StationDTO updateStation(Long id, StationUpdateDTO updateDTO) {
        StationEntity entity = findStationById(id);

        if (updateDTO.name() != null) {
            entity.setName(updateDTO.name());
        }
        if (updateDTO.latitude() != null) {
            entity.setLatitude(updateDTO.latitude());
        }
        if (updateDTO.longitude() != null) {
            entity.setLongitude(updateDTO.longitude());
        }
        if (updateDTO.location() != null) {
            entity.setLocation(updateDTO.location());
        }

        StationEntity updatedEntity = stationRepository.save(entity);
        return stationMapper.toDTO(updatedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public StationAvailabilityDTO getStationAvailability(Long id) {
        StationEntity entity = findStationById(id);
        return stationMapper.toAvailabilityDTO(entity);
    }

    private StationEntity findStationById(Long id) {
        return stationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Station not found with id: " + id));
    }
}