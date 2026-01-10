package org.example.service.interfaces;

import org.example.dto.*;

import java.util.List;

/**
 * Service interface for station management.
 * Handles operations related to charging stations, including creation, updates, and availability.
 *
 * @author Alexandru Tudose
 * @version 1.0
 */
public interface IStationService {

    /**
     * Retrieves a list of all charging stations.
     *
     * @return a list of station DTOs
     */
    List<StationDTO> listStations();

    /**
     * Retrieves a specific charging station by its unique identifier.
     *
     * @param id the unique identifier of the station
     * @return the station DTO
     * @throws jakarta.persistence.EntityNotFoundException if the station is not found
     */
    StationDTO getStationById(Long id);

    /**
     * Creates a new charging station.
     *
     * @param createDTO the data transfer object containing station details
     * @return the created station DTO
     */
    StationDTO createStation(StationCreateDTO createDTO);

    /**
     * Updates an existing charging station.
     *
     * @param id the unique identifier of the station to update
     * @param updateDTO the data transfer object containing updated station details
     * @return the updated station DTO
     * @throws jakarta.persistence.EntityNotFoundException if the station is not found
     */
    StationDTO updateStation(Long id, StationUpdateDTO updateDTO);

    /**
     * Retrieves the availability status of a specific station.
     *
     * @param id the unique identifier of the station
     * @return the station availability DTO
     * @throws jakarta.persistence.EntityNotFoundException if the station is not found
     */
    StationAvailabilityDTO getStationAvailability(Long id);

    /**
     * Calculates utilization metrics for a specific station by aggregating billing data.
     *
     * @param id the unique identifier of the station
     * @return the utilization metrics DTO
     * @throws jakarta.persistence.EntityNotFoundException if the station is not found
     */
    UtilizationMetricsDTO getUtilizationMetrics(Long id);
}