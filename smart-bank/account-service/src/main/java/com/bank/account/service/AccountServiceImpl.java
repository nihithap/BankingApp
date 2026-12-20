package com.bank.account.service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.account.dto.request.BalanceUpdateRequest;
import com.bank.account.dto.request.CreateAccountRequest;
import com.bank.account.dto.response.AccountResponse;
import com.bank.account.dto.response.BalanceResponse;
import com.bank.account.exception.AccountNotFoundException;
import com.bank.account.exception.InactiveAccountException;
import com.bank.account.exception.InsufficientBalanceException;
import com.bank.account.kafka.AccountEventProducer;
import com.bank.account.model.Account;
import com.bank.account.model.AccountStatus;
import com.bank.account.repository.AccountRepository;
import com.bank.common.event.AccountCreatedEvent;
import com.bank.common.event.AuditLogEvent;
import com.bank.common.event.BalanceUpdatedEvent;

@Service
public class AccountServiceImpl implements AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountServiceImpl.class);

    private final AccountRepository accountRepository;
    private final AccountEventProducer eventProducer;
    private final SecureRandom secureRandom = new SecureRandom();

    public AccountServiceImpl(AccountRepository accountRepository, AccountEventProducer eventProducer) {
        this.accountRepository = accountRepository;
        this.eventProducer = eventProducer;
    }

    @Override
    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        String accountNumber = generateUniqueAccountNumber();

        BigDecimal initialDeposit = request.initialDeposit() != null ? request.initialDeposit() : BigDecimal.ZERO;

        Account account = Account.builder()
                .accountNumber(accountNumber)
                .customerId(request.customerId())
                .accountType(request.accountType())
                .status(AccountStatus.ACTIVE)
                .balance(initialDeposit)
                .currency(request.currency())
                .branchCode(request.branchCode())
                .build();

        Account savedAccount = accountRepository.save(account);
        log.info("Created new account {} for customer {}", savedAccount.getAccountNumber(), savedAccount.getCustomerId());

        // Publish AccountCreatedEvent to Kafka
        eventProducer.publishAccountCreated(new AccountCreatedEvent(
                UUID.randomUUID().toString(),
                savedAccount.getAccountNumber(),
                savedAccount.getCustomerId(),
                savedAccount.getAccountType().name(),
                savedAccount.getBalance(),
                savedAccount.getCurrency().name(),
                LocalDateTime.now()
        ));

        // Publish Audit log event
        eventProducer.publishAuditLog(new AuditLogEvent(
                UUID.randomUUID().toString(),
                "account-service",
                "CREATE_ACCOUNT",
                "ACCOUNT",
                savedAccount.getAccountNumber(),
                savedAccount.getCustomerId(),
                "SUCCESS",
                "Account created with initial balance: " + savedAccount.getBalance(),
                LocalDateTime.now()
        ));

        return mapToAccountResponse(savedAccount);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccountDetails(String accountNumber) {
        Account account = findAccountByNumber(accountNumber);
        return mapToAccountResponse(account);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAccountsByCustomerId(Long customerId) {
        List<Account> accounts = accountRepository.findByCustomerId(customerId);
        return accounts.stream()
                .map(this::mapToAccountResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BalanceResponse getBalance(String accountNumber) {
        Account account = findAccountByNumber(accountNumber);
        return mapToBalanceResponse(account);
    }

    @Override
    @Transactional
    public BalanceResponse updateBalance(String accountNumber, BalanceUpdateRequest request) {
        Account account = accountRepository.findByAccountNumberWithLock(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with account number: " + accountNumber));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new InactiveAccountException("Cannot transact on account with status: " + account.getStatus());
        }

        BigDecimal oldBalance = account.getBalance();
        BigDecimal amount = request.amount();
        String operation = request.operation().toUpperCase();

        if ("DEBIT".equals(operation)) {
            if (account.getBalance().compareTo(amount) < 0) {
                throw new InsufficientBalanceException(
                    "Insufficient balance. Current: " + account.getBalance() + ", Requested debit: " + amount
                );
            }
            account.setBalance(account.getBalance().subtract(amount));
        } else if ("CREDIT".equals(operation)) {
            account.setBalance(account.getBalance().add(amount));
        }

        Account updatedAccount = accountRepository.save(account);
        log.info("Updated balance for account {}: Operation={}, Amount={}, NewBalance={}, Ref={}",
                accountNumber, operation, amount, updatedAccount.getBalance(), request.transactionReference());

        // Publish BalanceUpdatedEvent to Kafka
        eventProducer.publishBalanceUpdated(new BalanceUpdatedEvent(
                UUID.randomUUID().toString(),
                accountNumber,
                updatedAccount.getCustomerId(),
                oldBalance,
                updatedAccount.getBalance(),
                operation,
                request.transactionReference(),
                LocalDateTime.now()
        ));

        return mapToBalanceResponse(updatedAccount);
    }

    private Account findAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with account number: " + accountNumber));
    }

    private String generateUniqueAccountNumber() {
        String accountNumber;
        do {
            long number = 1000000000L + (long) (secureRandom.nextDouble() * 9000000000L);
            accountNumber = String.valueOf(number);
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }

    private AccountResponse mapToAccountResponse(Account account) {
        return new AccountResponse(
                account.getAccountNumber(),
                account.getCustomerId(),
                account.getAccountType(),
                account.getBalance(),
                account.getStatus(),
                account.getCurrency(),
                account.getBranchCode(),
                account.getCreatedAt()
        );
    }

    private BalanceResponse mapToBalanceResponse(Account account) {
        return new BalanceResponse(
                account.getAccountNumber(),
                account.getBalance(),
                account.getCurrency(),
                account.getStatus()
        );
    }
}
