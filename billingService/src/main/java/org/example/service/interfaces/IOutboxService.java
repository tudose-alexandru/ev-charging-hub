package org.example.service.interfaces;

public interface IOutboxService {
    void saveEvent(String type, String payload);
}
