package org.example.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.Map;

@Component
@Slf4j
public class CustomErrorDecoder implements ErrorDecoder {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Exception decode(String methodKey, Response response) {
        String message = "External service error";
        try (InputStream bodyIs = response.body().asInputStream()) {
            Map<String, Object> body = objectMapper.readValue(bodyIs, Map.class);
            if (body.containsKey("message")) {
                message = body.get("message").toString();
            }
        } catch (Exception e) {
            log.warn("Failed to decode error body for method {}: {}", methodKey, e.getMessage());
        }

        return switch (response.status()) {
            case 404 -> new jakarta.persistence.EntityNotFoundException(message);
            case 409 -> new IllegalStateException(message);
            default -> new RuntimeException(message);
        };
    }
}
