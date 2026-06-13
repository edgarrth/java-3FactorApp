package com.example.payment3factor.domain.event;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PaymentCreatedEvent(UUID paymentId, String externalId, String debtorAccount, String creditorAccount, BigDecimal amount, String currency, OffsetDateTime occurredAt) {}
