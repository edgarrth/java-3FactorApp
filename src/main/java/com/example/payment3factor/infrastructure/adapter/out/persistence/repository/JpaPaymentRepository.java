package com.example.payment3factor.infrastructure.adapter.out.persistence.repository;

import com.example.payment3factor.infrastructure.adapter.out.persistence.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface JpaPaymentRepository extends JpaRepository<PaymentEntity, UUID> {}
