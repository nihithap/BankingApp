package com.bank.common.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountCreatedEvent(
    String eventId,
    String accountNumber,
    Long customerId,
    String accountType,
    BigDecimal initialBalance,
    String currency,
    LocalDateTime timestamp
) {}
