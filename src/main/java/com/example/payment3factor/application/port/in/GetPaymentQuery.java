package com.example.payment3factor.application.port.in;
import java.util.List;
import java.util.UUID;
public interface GetPaymentQuery { PaymentResponse getById(UUID id); List<PaymentResponse> list(); }
