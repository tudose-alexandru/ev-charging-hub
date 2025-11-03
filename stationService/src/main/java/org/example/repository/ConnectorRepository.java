package org.example.repository;

import org.example.entity.ConnectorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConnectorRepository extends JpaRepository<ConnectorEntity, Long> {
    List<ConnectorEntity> findByStationId(Long stationId);
}