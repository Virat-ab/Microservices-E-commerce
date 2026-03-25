package com.ecommerce.payment.model;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "payments")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(nullable = false) private UUID orderId;
    @Column(nullable = false) private UUID customerId;
    @Column(nullable = false, precision = 19, scale = 4) private BigDecimal amount;
    @Column(nullable = false) private String currency;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    @Builder.Default private PaymentStatus status = PaymentStatus.PENDING;
    private String paymentMethod;
    private String transactionRef;
    private String gatewayResponse;
    private String failureReason;
    @Version private Long version;
    @CreationTimestamp private Instant createdAt;
    private Instant processedAt;
}
