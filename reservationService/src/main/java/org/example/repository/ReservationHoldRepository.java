package org.example.repository;

import org.example.entity.ReservationHoldEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationHoldRepository extends JpaRepository<ReservationHoldEntity, Long> {

    List<ReservationHoldEntity> findByUserId(Long userId);

    List<ReservationHoldEntity> findByConnectorId(Long connectorId);

    Optional<ReservationHoldEntity> findByUserIdAndConnectorId(Long userId, Long connectorId);

    @Query("SELECT h FROM ReservationHoldEntity h WHERE h.expiresAt < :now")
    List<ReservationHoldEntity> findExpiredHolds(@Param("now") OffsetDateTime now);

    @Query("SELECT h FROM ReservationHoldEntity h WHERE h.connectorId = :connectorId " +
            "AND h.expiresAt > :now " +
            "AND ((h.startTs < :endTs AND h.endTs > :startTs))")
    List<ReservationHoldEntity> findActiveOverlappingHolds(
            @Param("connectorId") Long connectorId,
            @Param("startTs") OffsetDateTime startTs,
            @Param("endTs") OffsetDateTime endTs,
            @Param("now") OffsetDateTime now
    );

    void deleteByExpiresAtBefore(OffsetDateTime expiresAt);
}