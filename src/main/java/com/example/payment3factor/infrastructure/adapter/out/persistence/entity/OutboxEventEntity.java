package com.example.payment3factor.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "outbox_events")
public class OutboxEventEntity {
    @Id public UUID id;
    @Column(nullable = false) public UUID aggregateId;
    @Column(nullable = false) public String aggregateType;
    @Column(nullable = false) public String eventType;
    @Column(nullable = false, columnDefinition = "jsonb") public String payload;
    @Column(nullable = false) public String status;
    @Column(nullable = false) public int attempts;
    @Column(nullable = false) public OffsetDateTime nextAttemptAt;
    @Column(nullable = false) public OffsetDateTime createdAt;
    public OffsetDateTime processedAt;
}
