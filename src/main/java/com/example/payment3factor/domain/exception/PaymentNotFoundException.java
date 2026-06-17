package com.example.payment3factor.domain.exception;
public class PaymentNotFoundException extends RuntimeException { public PaymentNotFoundException(String id) { super("Payment not found: " + id); } }
