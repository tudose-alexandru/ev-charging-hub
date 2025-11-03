package org.example.service.interfaces;

import org.example.dto.StationAvailabilityDTO;
import org.example.dto.StationCreateDTO;
import org.example.dto.StationDTO;
import org.example.dto.StationUpdateDTO;

import java.util.List;

public interface IStationService {

    /**
     * Corespunde cu: GET /stations
     */
    List<StationDTO> listStations();

    /**
     * Corespunde cu: GET /stations/{id}
     */
    StationDTO getStationById(Long id);

    /**
     * Corespunde cu: POST /stations
     */
    StationDTO createStation(StationCreateDTO createDTO);

    /**
     * Corespunde cu: PATCH /stations/{id}
     */
    StationDTO updateStation(Long id, StationUpdateDTO updateDTO);

    /**
     * Corespunde cu: GET /stations/{id}/availability
     */
    StationAvailabilityDTO getStationAvailability(Long id);
}