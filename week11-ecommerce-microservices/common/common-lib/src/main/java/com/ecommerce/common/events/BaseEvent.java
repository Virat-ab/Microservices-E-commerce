package com.ecommerce.common.events;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.time.Instant;
import java.util.UUID;

@Data @SuperBuilder @NoArgsConstructor @AllArgsConstructor
public abstract class BaseEvent {
    @Builder.Default private String eventId = UUID.randomUUID().toString();
    private String eventType;
    @Builder.Default private Instant timestamp = Instant.now();
    private String aggregateId;
    @Builder.Default private int version = 1;
}
