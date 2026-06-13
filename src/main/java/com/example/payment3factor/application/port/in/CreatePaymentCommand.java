package com.example.payment3factor.application.port.in;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreatePaymentCommand(
        @NotBlank String externalId,
        @NotBlank String debtorAccount,
        @NotBlank String creditorAccount,
        @NotNull @Positive BigDecimal amount,
        @NotBlank @Size(min = 3, max = 3) String currency,
        String description
) {}
