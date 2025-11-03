package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.IdempotencyKey;
import org.example.repository.IdempotencyKeyRepository;
import org.example.service.interfaces.IIdempotencyService;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IdempotencyService implements IIdempotencyService {

    private final IdempotencyKeyRepository repository;

    @Override
    public Optional<String> getResponse(String key) {
        return repository.findById(key).map(IdempotencyKey::getResponse);
    }

    @Override
    public void saveResponse(String key, String response) {
        IdempotencyKey entity = new IdempotencyKey();
        entity.setKey(key);
        entity.setResponse(response);
        entity.setCreatedAt(OffsetDateTime.now());
        repository.save(entity);
    }
}
