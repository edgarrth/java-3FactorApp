package com.example.payment3factor.application.service;

import com.example.payment3factor.application.port.in.*;
import com.example.payment3factor.application.port.out.OutboxEventPort;
import com.example.payment3factor.application.port.out.PaymentRepositoryPort;
import com.example.payment3factor.domain.event.PaymentCreatedEvent;
import com.example.payment3factor.domain.exception.PaymentNotFoundException;
import com.example.payment3factor.domain.model.Money;
import com.example.payment3factor.domain.model.Payment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Currency;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentApplicationService implements CreatePaymentUseCase, GetPaymentQuery {
    private final PaymentRepositoryPort paymentRepository;
    private final OutboxEventPort outboxEventPort;

    public PaymentApplicationService(PaymentRepositoryPort paymentRepository, OutboxEventPort outboxEventPort) {
        this.paymentRepository = paymentRepository;
        this.outboxEventPort = outboxEventPort;
    }

    @Override
    @Transactional
    public PaymentResponse create(CreatePaymentCommand command) {
        Payment payment = Payment.create(
                command.externalId(), command.debtorAccount(), command.creditorAccount(),
                new Money(command.amount(), Currency.getInstance(command.currency().toUpperCase())), command.description());
        Payment saved = paymentRepository.save(payment);
        outboxEventPort.append(new PaymentCreatedEvent(saved.id(), saved.externalId(), saved.debtorAccount(), saved.creditorAccount(),
                saved.money().amount(), saved.money().currency().getCurrencyCode(), OffsetDateTime.now()));
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getById(UUID id) {
        return paymentRepository.findById(id).map(this::toResponse).orElseThrow(() -> new PaymentNotFoundException(id.toString()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> list() { return paymentRepository.findAll().stream().map(this::toResponse).toList(); }

    private PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(p.id(), p.externalId(), p.debtorAccount(), p.creditorAccount(), p.money().amount(),
                p.money().currency().getCurrencyCode(), p.status(), p.description(), p.riskScore(), p.createdAt(), p.updatedAt());
    }
}
