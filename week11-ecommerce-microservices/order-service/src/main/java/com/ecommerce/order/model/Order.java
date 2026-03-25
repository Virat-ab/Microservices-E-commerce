package com.ecommerce.order.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false) private UUID customerId;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    @Builder.Default private OrderStatus status = OrderStatus.PENDING;
    @Column(nullable = false, precision = 19, scale = 4) private BigDecimal totalAmount;
    private String shippingAddress;
    private String paymentId;
    private String cancellationReason;
    private Instant confirmedAt;
    private Instant cancelledAt;
    @Version private Long version;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @Builder.Default private List<OrderItem> items = new ArrayList<>();
    @CreationTimestamp private Instant createdAt;
    @UpdateTimestamp private Instant updatedAt;
}
