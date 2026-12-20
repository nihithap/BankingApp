package com.bank.common.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BalanceUpdatedEvent(
    String eventId,
    String accountNumber,
    Long customerId,
    BigDecimal oldBalance,
    BigDecimal newBalance,
    String operation,
    String transactionReference,
    LocalDateTime timestamp
) {}
