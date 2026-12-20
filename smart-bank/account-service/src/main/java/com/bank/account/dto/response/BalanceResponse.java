package com.bank.account.dto.response;

import java.math.BigDecimal;

import com.bank.account.model.AccountStatus;
import com.bank.account.model.Currency;

public record BalanceResponse(
    String accountNumber,
    BigDecimal balance,
    Currency currency,
    AccountStatus status
) {}
