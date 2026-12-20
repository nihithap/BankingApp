package com.bank.account.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record BalanceUpdateRequest(
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    BigDecimal amount,

    @NotBlank(message = "Operation is required (CREDIT or DEBIT)")
    @Pattern(regexp = "^(CREDIT|DEBIT)$", message = "Operation must be either CREDIT or DEBIT")
    String operation,

    @NotBlank(message = "Transaction reference is required")
    String transactionReference
) {}
