package com.ecommerce.common.events;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.math.BigDecimal;

@Data @SuperBuilder @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class PaymentCompletedEvent extends BaseEvent {
    private String orderId;
    private String paymentId;
    private String customerId;
    private BigDecimal amount;
    private String paymentMethod;
    private String transactionRef;
}
