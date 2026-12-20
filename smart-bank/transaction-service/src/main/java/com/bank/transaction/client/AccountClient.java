package com.bank.transaction.client;

import java.math.BigDecimal;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "account-service", path = "/api/v1/accounts")
public interface AccountClient {

    @GetMapping("/{accountNumber}")
    AccountApiResponse<AccountDto> getAccountDetails(@PathVariable("accountNumber") String accountNumber);

    @GetMapping("/{accountNumber}/balance")
    AccountApiResponse<BalanceDto> getBalance(@PathVariable("accountNumber") String accountNumber);

    @PatchMapping("/{accountNumber}/balance")
    AccountApiResponse<BalanceDto> updateBalance(
            @PathVariable("accountNumber") String accountNumber,
            @RequestBody BalanceUpdateDto request
    );

    record AccountApiResponse<T>(boolean success, String message, T data) {}
    record AccountDto(String accountNumber, Long customerId, String accountType, BigDecimal balance, String status, String currency) {}
    record BalanceDto(String accountNumber, BigDecimal balance, String currency, String status) {}
    record BalanceUpdateDto(BigDecimal amount, String operation, String transactionReference) {}
}
