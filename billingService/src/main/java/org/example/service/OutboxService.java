package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Outbox;
import org.example.repository.OutboxRepository;
import org.example.service.interfaces.IOutboxService;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class OutboxService implements IOutboxService {

    private final OutboxRepository repository;

    @Override
    public void saveEvent(String type, String payload) {
        Outbox e = new Outbox();
        e.setType(type);
        e.setPayload(payload);
        e.setCreatedAt(OffsetDateTime.now());
        repository.save(e);
    }
}
