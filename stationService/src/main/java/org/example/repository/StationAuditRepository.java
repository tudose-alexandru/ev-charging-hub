package org.example.repository;

import org.example.entity.StationAuditEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StationAuditRepository extends JpaRepository<StationAuditEntity, Long> {
}