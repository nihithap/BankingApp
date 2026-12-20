package com.bank.ai.client;

import java.math.BigDecimal;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "account-service", path = "/api/v1/accounts")
public interface AccountClient {

    @GetMapping("/{accountNumber}/balance")
    ApiResponse<BalanceDto> getBalance(@PathVariable("accountNumber") String accountNumber);

    record ApiResponse<T>(boolean success, String message, T data) {}
    record BalanceDto(String accountNumber, BigDecimal balance, String currency, String status) {}
}
