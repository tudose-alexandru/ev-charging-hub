package org.example.repository;

import org.example.entity.ReservationAuditEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservationAuditRepository extends JpaRepository<ReservationAuditEntity, Long> {

    List<ReservationAuditEntity> findByReservationId(Long reservationId);

    List<ReservationAuditEntity> findByReservationIdOrderByChangedAtDesc(Long reservationId);
}