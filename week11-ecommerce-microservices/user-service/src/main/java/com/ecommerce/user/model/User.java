package com.ecommerce.user.model;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "users")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class User {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(nullable = false, unique = true) private String email;
    @Column(nullable = false) private String passwordHash;
    @Column(nullable = false) private String firstName;
    @Column(nullable = false) private String lastName;
    private String phoneNumber;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    @Builder.Default private UserRole role = UserRole.CUSTOMER;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    @Builder.Default private UserStatus status = UserStatus.ACTIVE;
    @CreationTimestamp private Instant createdAt;
    private Instant lastLoginAt;
}
