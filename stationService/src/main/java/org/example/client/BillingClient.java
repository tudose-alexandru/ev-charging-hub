package org.example.client;

import org.example.dto.SessionDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "billing-service")
public interface BillingClient {

    @GetMapping("/sessions")
    List<SessionDTO> searchSessions(@RequestParam(value = "connectorIds", required = false) List<Long> connectorIds);
}
