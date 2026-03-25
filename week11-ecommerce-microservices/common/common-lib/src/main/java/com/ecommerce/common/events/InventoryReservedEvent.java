package com.ecommerce.common.events;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data @SuperBuilder @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class InventoryReservedEvent extends BaseEvent {
    private String orderId;
    private String reservationId;
    private boolean success;
    private String failureReason;
}
