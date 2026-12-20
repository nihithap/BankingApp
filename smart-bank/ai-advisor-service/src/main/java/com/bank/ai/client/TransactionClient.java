package com.bank.ai.client;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "transaction-service", path = "/api/v1/transactions")
public interface TransactionClient {

    @GetMapping("/customer/{customerId}")
    ApiResponse<List<TransactionDto>> getTransactionsByCustomer(@PathVariable("customerId") Long customerId);

    record ApiResponse<T>(boolean success, String message, T data) {}
    record TransactionDto(
        String transactionId,
        String referenceNumber,
        String sourceAccountNumber,
        String targetAccountNumber,
        Long customerId,
        BigDecimal amount,
        String type,
        String status,
        String description,
        LocalDateTime createdAt
    ) {}
}
