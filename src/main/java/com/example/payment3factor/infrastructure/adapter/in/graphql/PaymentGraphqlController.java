package com.example.payment3factor.infrastructure.adapter.in.graphql;

import com.example.payment3factor.application.port.in.*;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Controller
public class PaymentGraphqlController {
    private final CreatePaymentUseCase createPaymentUseCase;
    private final GetPaymentQuery getPaymentQuery;

    public PaymentGraphqlController(CreatePaymentUseCase createPaymentUseCase, GetPaymentQuery getPaymentQuery) {
        this.createPaymentUseCase = createPaymentUseCase;
        this.getPaymentQuery = getPaymentQuery;
    }

    @QueryMapping
    public List<PaymentResponse> payments() { return getPaymentQuery.list(); }

    @QueryMapping
    public PaymentResponse payment(@Argument String id) { return getPaymentQuery.getById(UUID.fromString(id)); }

    @MutationMapping
    public PaymentResponse createPayment(@Argument PaymentInput input) {
        return createPaymentUseCase.create(new CreatePaymentCommand(input.externalId(), input.debtorAccount(), input.creditorAccount(), new BigDecimal(input.amount()), input.currency(), input.description()));
    }

    public record PaymentInput(String externalId, String debtorAccount, String creditorAccount, String amount, String currency, String description) {}
}
