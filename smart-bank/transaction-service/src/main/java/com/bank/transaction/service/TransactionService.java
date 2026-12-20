package com.bank.transaction.service;

import java.util.List;

import com.bank.transaction.dto.DepositRequest;
import com.bank.transaction.dto.FundTransferRequest;
import com.bank.transaction.dto.TransactionResponse;
import com.bank.transaction.dto.WithdrawalRequest;

public interface TransactionService {

    TransactionResponse transferFunds(FundTransferRequest request);

    TransactionResponse deposit(DepositRequest request);

    TransactionResponse withdraw(WithdrawalRequest request);

    List<TransactionResponse> getTransactionsByAccount(String accountNumber);

    List<TransactionResponse> getTransactionsByCustomer(Long customerId);

    TransactionResponse getTransactionByReference(String referenceNumber);
}
