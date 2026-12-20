package com.bank.account.dto.request;

import java.math.BigDecimal;

import com.bank.account.model.AccountType;
import com.bank.account.model.Currency;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record CreateAccountRequest(
    @NotNull(message = "Customer ID is required")
    Long customerId,

    @NotNull(message = "Account type is required")
    AccountType accountType,

    String branchCode,

    @NotNull(message = "Currency is required")
    Currency currency,

    @DecimalMin(value = "0.0", inclusive = true, message = "Initial deposit cannot be negative")
    BigDecimal initialDeposit
) {}
