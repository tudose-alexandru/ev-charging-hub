package org.example.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity
@Builder
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "idempotency_key")
public class IdempotencyKey {

    @Id
    @Column(name = "key", nullable = false, updatable = false, length = 128)
    private String key;

    @Lob
    @Column(name = "response", nullable = false)
    private String response;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }
}
