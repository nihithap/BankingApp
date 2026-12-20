package com.bank.ai.dto;

public record ChatRequest(
    String message,
    Long customerId,
    String accountNumber
) {}
