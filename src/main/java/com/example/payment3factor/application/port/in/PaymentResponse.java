package com.example.payment3factor.application.port.in;

import com.example.payment3factor.domain.model.PaymentStatus;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PaymentResponse(UUID id, String externalId, String debtorAccount, String creditorAccount,
                              BigDecimal amount, String currency, PaymentStatus status, String description,
                              Integer riskScore, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}
