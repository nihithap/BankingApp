package com.bank.account.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.bank.account.model.AccountStatus;
import com.bank.account.model.AccountType;
import com.bank.account.model.Currency;

public record AccountResponse(
    String accountNumber,
    Long customerId,
    AccountType accountType,
    BigDecimal balance,
    AccountStatus status,
    Currency currency,
    String branchCode,
    LocalDateTime createdAt
) {}
