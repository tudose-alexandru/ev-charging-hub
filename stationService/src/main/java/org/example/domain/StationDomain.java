package org.example.domain;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.StationCreateDTO;
import org.example.dto.StationUpdateDTO;
import org.example.entity.StationEntity;
import org.example.mapper.StationMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class StationDomain {

    private final StationMapper stationMapper;

    public StationEntity create(StationCreateDTO createDTO) {
        log.debug("Domain: Creating station with name: {}", createDTO.name());
        return stationMapper.toEntity(createDTO);
    }

    public void update(StationEntity entity, StationUpdateDTO updateDTO) {
        log.debug("Domain: Updating station: {}", entity.getId());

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
    }
}
