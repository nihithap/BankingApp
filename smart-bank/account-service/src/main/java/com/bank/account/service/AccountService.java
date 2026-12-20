package com.bank.account.service;

import java.util.List;

import com.bank.account.dto.request.BalanceUpdateRequest;
import com.bank.account.dto.request.CreateAccountRequest;
import com.bank.account.dto.response.AccountResponse;
import com.bank.account.dto.response.BalanceResponse;

public interface AccountService {

    AccountResponse createAccount(CreateAccountRequest request);

    AccountResponse getAccountDetails(String accountNumber);

    List<AccountResponse> getAccountsByCustomerId(Long customerId);

    BalanceResponse getBalance(String accountNumber);

    BalanceResponse updateBalance(String accountNumber, BalanceUpdateRequest request);
}
