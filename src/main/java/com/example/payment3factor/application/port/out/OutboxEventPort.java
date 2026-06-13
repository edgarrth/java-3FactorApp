package com.example.payment3factor.application.port.out;

import com.example.payment3factor.domain.event.PaymentCreatedEvent;

public interface OutboxEventPort { void append(PaymentCreatedEvent event); }
