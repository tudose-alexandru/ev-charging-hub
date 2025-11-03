package org.example.repository;

import org.example.entity.ReservationEntity;
import org.example.entity.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<ReservationEntity, Long> {

    List<ReservationEntity> findByUserId(Long userId);

    List<ReservationEntity> findByConnectorId(Long connectorId);

    List<ReservationEntity> findByStatus(ReservationStatus status);

    List<ReservationEntity> findByUserIdAndStatus(Long userId, ReservationStatus status);

    List<ReservationEntity> findByConnectorIdAndStatus(Long connectorId, ReservationStatus status);

    @Query("SELECT r FROM ReservationEntity r WHERE r.connectorId = :connectorId " +
            "AND r.status IN ('PENDING', 'CONFIRMED') " +
            "AND ((r.startTs < :endTs AND r.endTs > :startTs))")
    List<ReservationEntity> findOverlappingReservations(
            @Param("connectorId") Long connectorId,
            @Param("startTs") OffsetDateTime startTs,
            @Param("endTs") OffsetDateTime endTs
    );

    @Query("SELECT r FROM ReservationEntity r WHERE " +
            "(:userId IS NULL OR r.userId = :userId) AND " +
            "(:connectorId IS NULL OR r.connectorId = :connectorId) AND " +
            "(:status IS NULL OR r.status = :status) AND " +
            "(:startDate IS NULL OR r.startTs >= :startDate) AND " +
            "(:endDate IS NULL OR r.endTs <= :endDate)")
    List<ReservationEntity> searchReservations(
            @Param("userId") Long userId,
            @Param("connectorId") Long connectorId,
            @Param("status") ReservationStatus status,
            @Param("startDate") OffsetDateTime startDate,
            @Param("endDate") OffsetDateTime endDate
    );
}