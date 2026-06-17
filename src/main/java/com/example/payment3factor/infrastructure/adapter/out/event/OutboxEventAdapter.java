package com.example.payment3factor.infrastructure.adapter.out.event;

import com.example.payment3factor.application.port.out.OutboxEventPort;
import com.example.payment3factor.domain.event.PaymentCreatedEvent;
import com.example.payment3factor.infrastructure.adapter.out.persistence.entity.OutboxEventEntity;
import com.example.payment3factor.infrastructure.adapter.out.persistence.repository.JpaOutboxRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class OutboxEventAdapter implements OutboxEventPort {
    private final JpaOutboxRepository repository;
    private final ObjectMapper objectMapper;

    public OutboxEventAdapter(JpaOutboxRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void append(PaymentCreatedEvent event) {
        try {
            OutboxEventEntity entity = new OutboxEventEntity();
            entity.id = UUID.randomUUID();
            entity.aggregateId = event.paymentId();
            entity.aggregateType = "Payment";
            entity.eventType = "PaymentCreated";
            entity.payload = objectMapper.writeValueAsString(event);
            entity.status = "PENDING";
            entity.attempts = 0;
            entity.nextAttemptAt = OffsetDateTime.now();
            entity.createdAt = OffsetDateTime.now();
            repository.save(entity);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Cannot serialize outbox event", ex);
        }
    }
}
