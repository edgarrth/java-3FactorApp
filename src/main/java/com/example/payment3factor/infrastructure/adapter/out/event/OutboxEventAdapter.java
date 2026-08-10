package com.example.payment3factor.infrastructure.adapter.out.event;

import com.example.payment3factor.application.port.out.OutboxEventPort;
import com.example.payment3factor.domain.event.PaymentCreatedEvent;
import com.example.payment3factor.infrastructure.adapter.out.persistence.entity.OutboxEventEntity;
import com.example.payment3factor.infrastructure.adapter.out.persistence.repository.JpaOutboxRepository;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class OutboxEventAdapter implements OutboxEventPort {
    private final JpaOutboxRepository repository;
    private final JsonMapper jsonMapper;

    public OutboxEventAdapter(JpaOutboxRepository repository, JsonMapper jsonMapper) {
        this.repository = repository;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void append(PaymentCreatedEvent event) {
        try {
            OutboxEventEntity entity = new OutboxEventEntity();
            entity.id = UUID.randomUUID();
            entity.aggregateId = event.paymentId();
            entity.aggregateType = "Payment";
            entity.eventType = "PaymentCreated";
            entity.payload = jsonMapper.writeValueAsString(event);
            entity.status = "PENDING";
            entity.attempts = 0;
            entity.nextAttemptAt = OffsetDateTime.now();
            entity.createdAt = OffsetDateTime.now();
            repository.save(entity);
        } catch (JacksonException ex) {
            throw new IllegalStateException("Cannot serialize outbox event", ex);
        }
    }
}
