package com.example.payment3factor.infrastructure.adapter.out.persistence.entity;

import com.example.payment3factor.domain.model.PaymentStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "payments")
public class PaymentEntity {
    @Id public UUID id;
    @Column(nullable = false, unique = true) public String externalId;
    @Column(nullable = false) public String debtorAccount;
    @Column(nullable = false) public String creditorAccount;
    @Column(nullable = false) public BigDecimal amount;
    @Column(nullable = false, length = 3) public String currency;
    @Enumerated(EnumType.STRING) @Column(nullable = false) public PaymentStatus status;
    public String description;
    public Integer riskScore;
    @Column(nullable = false) public OffsetDateTime createdAt;
    @Column(nullable = false) public OffsetDateTime updatedAt;
}
