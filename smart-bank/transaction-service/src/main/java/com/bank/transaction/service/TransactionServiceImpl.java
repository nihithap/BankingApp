package com.bank.transaction.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.common.event.AuditLogEvent;
import com.bank.common.event.NotificationEvent;
import com.bank.common.event.TransactionCreatedEvent;
import com.bank.transaction.client.AccountClient;
import com.bank.transaction.client.AccountClient.AccountApiResponse;
import com.bank.transaction.client.AccountClient.AccountDto;
import com.bank.transaction.client.AccountClient.BalanceUpdateDto;
import com.bank.transaction.dto.DepositRequest;
import com.bank.transaction.dto.FundTransferRequest;
import com.bank.transaction.dto.TransactionResponse;
import com.bank.transaction.dto.WithdrawalRequest;
import com.bank.transaction.kafka.TransactionEventProducer;
import com.bank.transaction.model.Transaction;
import com.bank.transaction.model.TransactionStatus;
import com.bank.transaction.model.TransactionType;
import com.bank.transaction.repository.TransactionRepository;

@Service
public class TransactionServiceImpl implements TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionServiceImpl.class);

    private final TransactionRepository transactionRepository;
    private final AccountClient accountClient;
    private final TransactionEventProducer eventProducer;

    public TransactionServiceImpl(
            TransactionRepository transactionRepository,
            AccountClient accountClient,
            TransactionEventProducer eventProducer) {
        this.transactionRepository = transactionRepository;
        this.accountClient = accountClient;
        this.eventProducer = eventProducer;
    }

    @Override
    @Transactional
    public TransactionResponse transferFunds(FundTransferRequest request) {
        String referenceNumber = generateReferenceNumber("TRF");
        String transactionId = UUID.randomUUID().toString();

        if (request.sourceAccountNumber().equals(request.targetAccountNumber())) {
            throw new IllegalArgumentException("Source and target account numbers cannot be the same");
        }

        // 1. Verify source account
        AccountApiResponse<AccountDto> sourceAccountResp = accountClient.getAccountDetails(request.sourceAccountNumber());
        if (sourceAccountResp == null || sourceAccountResp.data() == null) {
            throw new IllegalArgumentException("Source account not found: " + request.sourceAccountNumber());
        }
        AccountDto sourceAccount = sourceAccountResp.data();

        // 2. Verify target account
        AccountApiResponse<AccountDto> targetAccountResp = accountClient.getAccountDetails(request.targetAccountNumber());
        if (targetAccountResp == null || targetAccountResp.data() == null) {
            throw new IllegalArgumentException("Target account not found: " + request.targetAccountNumber());
        }

        // 3. Debit source account
        accountClient.updateBalance(
                request.sourceAccountNumber(),
                new BalanceUpdateDto(request.amount(), "DEBIT", referenceNumber)
        );

        // 4. Credit target account
        accountClient.updateBalance(
                request.targetAccountNumber(),
                new BalanceUpdateDto(request.amount(), "CREDIT", referenceNumber)
        );

        // 5. Save transaction record
        Transaction transaction = Transaction.builder()
                .transactionId(transactionId)
                .referenceNumber(referenceNumber)
                .sourceAccountNumber(request.sourceAccountNumber())
                .targetAccountNumber(request.targetAccountNumber())
                .customerId(sourceAccount.customerId())
                .amount(request.amount())
                .type(TransactionType.TRANSFER)
                .status(TransactionStatus.COMPLETED)
                .description(request.description() != null ? request.description() : "Fund transfer")
                .createdAt(LocalDateTime.now())
                .build();

        Transaction saved = transactionRepository.save(transaction);
        log.info("Fund transfer completed: Ref={}, Amount={}", referenceNumber, request.amount());

        // 6. Publish Events
        publishEvents(saved, sourceAccount.customerId(), "Transfer of $" + request.amount() + " to " + request.targetAccountNumber() + " completed.");

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public TransactionResponse deposit(DepositRequest request) {
        String referenceNumber = generateReferenceNumber("DEP");
        String transactionId = UUID.randomUUID().toString();

        AccountApiResponse<AccountDto> accountResp = accountClient.getAccountDetails(request.accountNumber());
        if (accountResp == null || accountResp.data() == null) {
            throw new IllegalArgumentException("Account not found: " + request.accountNumber());
        }
        AccountDto account = accountResp.data();

        // Credit balance
        accountClient.updateBalance(
                request.accountNumber(),
                new BalanceUpdateDto(request.amount(), "CREDIT", referenceNumber)
        );

        Transaction transaction = Transaction.builder()
                .transactionId(transactionId)
                .referenceNumber(referenceNumber)
                .sourceAccountNumber(null)
                .targetAccountNumber(request.accountNumber())
                .customerId(account.customerId())
                .amount(request.amount())
                .type(TransactionType.DEPOSIT)
                .status(TransactionStatus.COMPLETED)
                .description(request.description() != null ? request.description() : "Cash Deposit")
                .createdAt(LocalDateTime.now())
                .build();

        Transaction saved = transactionRepository.save(transaction);
        publishEvents(saved, account.customerId(), "Deposit of $" + request.amount() + " completed.");

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public TransactionResponse withdraw(WithdrawalRequest request) {
        String referenceNumber = generateReferenceNumber("WTH");
        String transactionId = UUID.randomUUID().toString();

        AccountApiResponse<AccountDto> accountResp = accountClient.getAccountDetails(request.accountNumber());
        if (accountResp == null || accountResp.data() == null) {
            throw new IllegalArgumentException("Account not found: " + request.accountNumber());
        }
        AccountDto account = accountResp.data();

        // Debit balance
        accountClient.updateBalance(
                request.accountNumber(),
                new BalanceUpdateDto(request.amount(), "DEBIT", referenceNumber)
        );

        Transaction transaction = Transaction.builder()
                .transactionId(transactionId)
                .referenceNumber(referenceNumber)
                .sourceAccountNumber(request.accountNumber())
                .targetAccountNumber(null)
                .customerId(account.customerId())
                .amount(request.amount())
                .type(TransactionType.WITHDRAWAL)
                .status(TransactionStatus.COMPLETED)
                .description(request.description() != null ? request.description() : "ATM/Cash Withdrawal")
                .createdAt(LocalDateTime.now())
                .build();

        Transaction saved = transactionRepository.save(transaction);
        publishEvents(saved, account.customerId(), "Withdrawal of $" + request.amount() + " completed.");

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByAccount(String accountNumber) {
        return transactionRepository.findBySourceAccountNumberOrTargetAccountNumberOrderByCreatedAtDesc(accountNumber, accountNumber)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionsByCustomer(Long customerId) {
        return transactionRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionResponse getTransactionByReference(String referenceNumber) {
        Transaction tx = transactionRepository.findByReferenceNumber(referenceNumber)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found: " + referenceNumber));
        return mapToResponse(tx);
    }

    private void publishEvents(Transaction tx, Long customerId, String notificationMsg) {
        eventProducer.publishTransactionCompleted(new TransactionCreatedEvent(
                tx.getTransactionId(),
                tx.getReferenceNumber(),
                tx.getSourceAccountNumber(),
                tx.getTargetAccountNumber(),
                customerId,
                tx.getAmount(),
                tx.getType().name(),
                tx.getStatus().name(),
                tx.getDescription(),
                tx.getCreatedAt()
        ));

        eventProducer.publishNotification(new NotificationEvent(
                UUID.randomUUID().toString(),
                customerId,
                "customer" + customerId + "@smartbank.com",
                "+1-800-BANK",
                "Transaction Alert: " + tx.getType().name(),
                notificationMsg,
                tx.getType().name(),
                LocalDateTime.now()
        ));

        eventProducer.publishAuditLog(new AuditLogEvent(
                UUID.randomUUID().toString(),
                "transaction-service",
                tx.getType().name(),
                "TRANSACTION",
                tx.getReferenceNumber(),
                customerId,
                tx.getStatus().name(),
                tx.getDescription() + " | Amount: " + tx.getAmount(),
                LocalDateTime.now()
        ));
    }

    private String generateReferenceNumber(String prefix) {
        return prefix + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }

    private TransactionResponse mapToResponse(Transaction tx) {
        return new TransactionResponse(
                tx.getTransactionId(),
                tx.getReferenceNumber(),
                tx.getSourceAccountNumber(),
                tx.getTargetAccountNumber(),
                tx.getCustomerId(),
                tx.getAmount(),
                tx.getType(),
                tx.getStatus(),
                tx.getDescription(),
                tx.getCreatedAt()
        );
    }
}
