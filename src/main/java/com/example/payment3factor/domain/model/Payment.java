package com.example.payment3factor.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public class Payment {
    private final UUID id;
    private final String externalId;
    private final String debtorAccount;
    private final String creditorAccount;
    private final Money money;
    private PaymentStatus status;
    private final String description;
    private Integer riskScore;
    private final OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    private Payment(UUID id, String externalId, String debtorAccount, String creditorAccount, Money money,
                    PaymentStatus status, String description, Integer riskScore, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        this.id = id; this.externalId = externalId; this.debtorAccount = debtorAccount; this.creditorAccount = creditorAccount;
        this.money = money; this.status = status; this.description = description; this.riskScore = riskScore;
        this.createdAt = createdAt; this.updatedAt = updatedAt;
    }

    public static Payment create(String externalId, String debtorAccount, String creditorAccount, Money money, String description) {
        OffsetDateTime now = OffsetDateTime.now();
        return new Payment(UUID.randomUUID(), externalId, debtorAccount, creditorAccount, money, PaymentStatus.PENDING, description, null, now, now);
    }

    public static Payment restore(UUID id, String externalId, String debtorAccount, String creditorAccount, Money money,
                                  PaymentStatus status, String description, Integer riskScore, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        return new Payment(id, externalId, debtorAccount, creditorAccount, money, status, description, riskScore, createdAt, updatedAt);
    }

    public void approve(int riskScore) { this.status = PaymentStatus.APPROVED; this.riskScore = riskScore; this.updatedAt = OffsetDateTime.now(); }
    public void reject(int riskScore) { this.status = PaymentStatus.REJECTED; this.riskScore = riskScore; this.updatedAt = OffsetDateTime.now(); }
    public UUID id() { return id; }
    public String externalId() { return externalId; }
    public String debtorAccount() { return debtorAccount; }
    public String creditorAccount() { return creditorAccount; }
    public Money money() { return money; }
    public PaymentStatus status() { return status; }
    public String description() { return description; }
    public Integer riskScore() { return riskScore; }
    public OffsetDateTime createdAt() { return createdAt; }
    public OffsetDateTime updatedAt() { return updatedAt; }
}
