package com.bank.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.bank.transaction.model.TransactionStatus;
import com.bank.transaction.model.TransactionType;

public record TransactionResponse(
    String transactionId,
    String referenceNumber,
    String sourceAccountNumber,
    String targetAccountNumber,
    Long customerId,
    BigDecimal amount,
    TransactionType type,
    TransactionStatus status,
    String description,
    LocalDateTime createdAt
) {}
