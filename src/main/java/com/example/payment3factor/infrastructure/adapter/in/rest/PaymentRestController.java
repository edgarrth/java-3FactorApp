package com.example.payment3factor.infrastructure.adapter.in.rest;

import com.example.payment3factor.application.port.in.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/payments/v1/payments")
public class PaymentRestController {
    private final CreatePaymentUseCase createPaymentUseCase;
    private final GetPaymentQuery getPaymentQuery;

    public PaymentRestController(CreatePaymentUseCase createPaymentUseCase, GetPaymentQuery getPaymentQuery) {
        this.createPaymentUseCase = createPaymentUseCase;
        this.getPaymentQuery = getPaymentQuery;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse create(@Valid @RequestBody CreatePaymentCommand command) {
        return createPaymentUseCase.create(command);
    }

    @GetMapping("/{paymentId}")
    public PaymentResponse get(@PathVariable UUID paymentId) {
        return getPaymentQuery.getById(paymentId);
    }

    @GetMapping
    public List<PaymentResponse> list() {
        return getPaymentQuery.list();
    }
}
