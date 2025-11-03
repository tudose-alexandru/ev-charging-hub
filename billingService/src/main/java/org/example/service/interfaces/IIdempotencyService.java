package org.example.service.interfaces;

import java.util.Optional;

public interface IIdempotencyService {
    Optional<String> getResponse(String key);
    void saveResponse(String key, String response);
}
