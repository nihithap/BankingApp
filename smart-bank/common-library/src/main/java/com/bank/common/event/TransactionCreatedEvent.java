package com.bank.common.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionCreatedEvent(
    String transactionId,
    String referenceNumber,
    String sourceAccountNumber,
    String targetAccountNumber,
    Long customerId,
    BigDecimal amount,
    String type,
    String status,
    String description,
    LocalDateTime timestamp
) {}
