package com.bank.transaction.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bank.account.dto.response.ApiResponse;
import com.bank.transaction.dto.FundTransferRequest;
import com.bank.transaction.dto.TransactionResponse;
import com.bank.transaction.service.TransactionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/transfers")
public class TransferController {

    private final TransactionService transactionService;

    public TransferController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TransactionResponse>> transferFunds(@Valid @RequestBody FundTransferRequest request) {
        TransactionResponse response = transactionService.transferFunds(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Fund transfer completed successfully", response));
    }
}
