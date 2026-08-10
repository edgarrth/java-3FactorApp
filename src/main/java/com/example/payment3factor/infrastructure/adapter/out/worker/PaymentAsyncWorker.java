package com.example.payment3factor.infrastructure.adapter.out.worker;

import com.example.payment3factor.domain.event.PaymentCreatedEvent;
import com.example.payment3factor.domain.model.Payment;
import com.example.payment3factor.infrastructure.adapter.out.persistence.PaymentPersistenceAdapter;
import com.example.payment3factor.infrastructure.adapter.out.persistence.entity.OutboxEventEntity;
import com.example.payment3factor.infrastructure.adapter.out.persistence.repository.JpaOutboxRepository;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Component
public class PaymentAsyncWorker {
    private final JpaOutboxRepository outboxRepository;
    private final PaymentPersistenceAdapter paymentPersistenceAdapter;
    private final JsonMapper jsonMapper;
    private final int batchSize;
    private final int maxAttempts;

    public PaymentAsyncWorker(JpaOutboxRepository outboxRepository, PaymentPersistenceAdapter paymentPersistenceAdapter, JsonMapper jsonMapper,
                              @Value("${app.async-worker.batch-size:10}") int batchSize,
                              @Value("${app.async-worker.max-attempts:5}") int maxAttempts) {
        this.outboxRepository = outboxRepository;
        this.paymentPersistenceAdapter = paymentPersistenceAdapter;
        this.jsonMapper = jsonMapper;
        this.batchSize = batchSize;
        this.maxAttempts = maxAttempts;
    }

    @Scheduled(fixedDelayString = "${app.async-worker.poll-interval-ms:2500}")
    @Transactional
    public void processPendingEvents() {
        outboxRepository.findByStatusAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc("PENDING", OffsetDateTime.now(), PageRequest.of(0, batchSize)).forEach(this::process);
    }

    private void process(OutboxEventEntity event) {
        try {
            if (!"PaymentCreated".equals(event.eventType)) {
                event.status = "PROCESSED";
                event.processedAt = OffsetDateTime.now();
                outboxRepository.save(event);
                return;
            }
            PaymentCreatedEvent payload = jsonMapper.readValue(event.payload, PaymentCreatedEvent.class);
            Payment payment = paymentPersistenceAdapter.findById(payload.paymentId()).orElseThrow();
            int riskScore = calculateRiskScore(payload);
            if (riskScore >= 80) payment.reject(riskScore); else payment.approve(riskScore);
            paymentPersistenceAdapter.save(payment);
            event.status = "PROCESSED";
            event.processedAt = OffsetDateTime.now();
            outboxRepository.save(event);
        } catch (Exception ex) {
            event.attempts++;
            event.status = event.attempts >= maxAttempts ? "FAILED" : "PENDING";
            event.nextAttemptAt = OffsetDateTime.now().plusSeconds((long) Math.pow(2, event.attempts));
            outboxRepository.save(event);
        }
    }

    private int calculateRiskScore(PaymentCreatedEvent event) {
        int score = 20;
        if (event.amount().compareTo(new BigDecimal("5000")) > 0) score += 50;
        if (event.debtorAccount().equals(event.creditorAccount())) score += 40;
        if (!"PEN".equals(event.currency()) && !"USD".equals(event.currency())) score += 25;
        return Math.min(score, 100);
    }
}
