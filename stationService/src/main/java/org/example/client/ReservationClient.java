package org.example.client;

import org.example.dto.ReservationDTO;
import org.example.entity.enums.ReservationStatus;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "reservation-service")
public interface ReservationClient {

    @GetMapping("/reservations")
    List<ReservationDTO> searchReservations(
            @RequestParam(value = "connectorId", required = false) Long connectorId,
            @RequestParam(value = "status", required = false) ReservationStatus status
    );
}
