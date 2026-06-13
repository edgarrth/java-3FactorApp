package com.example.payment3factor.infrastructure.adapter.out.persistence;

import com.example.payment3factor.application.port.out.PaymentRepositoryPort;
import com.example.payment3factor.domain.model.Money;
import com.example.payment3factor.domain.model.Payment;
import com.example.payment3factor.infrastructure.adapter.out.persistence.entity.PaymentEntity;
import com.example.payment3factor.infrastructure.adapter.out.persistence.repository.JpaPaymentRepository;
import org.springframework.stereotype.Component;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class PaymentPersistenceAdapter implements PaymentRepositoryPort {
    private final JpaPaymentRepository repository;
    public PaymentPersistenceAdapter(JpaPaymentRepository repository) { this.repository = repository; }

    @Override public Payment save(Payment payment) { return toDomain(repository.save(toEntity(payment))); }
    @Override public Optional<Payment> findById(UUID id) { return repository.findById(id).map(this::toDomain); }
    @Override public List<Payment> findAll() { return repository.findAll().stream().map(this::toDomain).toList(); }

    private PaymentEntity toEntity(Payment p) {
        PaymentEntity e = new PaymentEntity();
        e.id = p.id(); e.externalId = p.externalId(); e.debtorAccount = p.debtorAccount(); e.creditorAccount = p.creditorAccount();
        e.amount = p.money().amount(); e.currency = p.money().currency().getCurrencyCode(); e.status = p.status(); e.description = p.description();
        e.riskScore = p.riskScore(); e.createdAt = p.createdAt(); e.updatedAt = p.updatedAt();
        return e;
    }

    private Payment toDomain(PaymentEntity e) {
        return Payment.restore(e.id, e.externalId, e.debtorAccount, e.creditorAccount,
                new Money(e.amount, Currency.getInstance(e.currency)), e.status, e.description, e.riskScore, e.createdAt, e.updatedAt);
    }
}
