package com.bank.audit.kafka;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.bank.audit.document.AuditRecord;
import com.bank.audit.service.AuditService;
import com.bank.common.event.AccountCreatedEvent;
import com.bank.common.event.AuditLogEvent;
import com.bank.common.event.BalanceUpdatedEvent;
import com.bank.common.event.TransactionCreatedEvent;

@Component
public class AuditKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(AuditKafkaConsumer.class);

    private final AuditService auditService;

    public AuditKafkaConsumer(AuditService auditService) {
        this.auditService = auditService;
    }

    @KafkaListener(topics = "bank.audit.log", groupId = "audit-log-group")
    public void consumeAuditLog(AuditLogEvent event) {
        log.info("Received AuditLogEvent: action={}, entity={}", event.action(), event.entityId());
        AuditRecord record = AuditRecord.builder()
                .serviceName(event.serviceName())
                .action(event.action())
                .entityType(event.entityType())
                .entityId(event.entityId())
                .customerId(event.customerId())
                .status(event.status())
                .details(event.details())
                .timestamp(event.timestamp() != null ? event.timestamp() : LocalDateTime.now())
                .build();
        auditService.logAudit(record);
    }

    @KafkaListener(topics = "account.created", groupId = "audit-account-group")
    public void consumeAccountCreated(AccountCreatedEvent event) {
        AuditRecord record = AuditRecord.builder()
                .serviceName("account-service")
                .action("ACCOUNT_CREATED")
                .entityType("ACCOUNT")
                .entityId(event.accountNumber())
                .customerId(event.customerId())
                .status("SUCCESS")
                .details("Account opened of type " + event.accountType() + " with balance " + event.initialBalance())
                .timestamp(event.timestamp() != null ? event.timestamp() : LocalDateTime.now())
                .build();
        auditService.logAudit(record);
    }

    @KafkaListener(topics = "account.balance.updated", groupId = "audit-balance-group")
    public void consumeBalanceUpdated(BalanceUpdatedEvent event) {
        AuditRecord record = AuditRecord.builder()
                .serviceName("account-service")
                .action("BALANCE_" + event.operation())
                .entityType("ACCOUNT")
                .entityId(event.accountNumber())
                .customerId(event.customerId())
                .status("SUCCESS")
                .details("Balance changed from " + event.oldBalance() + " to " + event.newBalance() + " (Ref: " + event.transactionReference() + ")")
                .timestamp(event.timestamp() != null ? event.timestamp() : LocalDateTime.now())
                .build();
        auditService.logAudit(record);
    }

    @KafkaListener(topics = "transaction.completed", groupId = "audit-txn-group")
    public void consumeTransactionCompleted(TransactionCreatedEvent event) {
        AuditRecord record = AuditRecord.builder()
                .serviceName("transaction-service")
                .action("TRANSACTION_" + event.type())
                .entityType("TRANSACTION")
                .entityId(event.referenceNumber())
                .customerId(event.customerId())
                .status(event.status())
                .details("Processed " + event.type() + " of $" + event.amount() + " (" + event.description() + ")")
                .timestamp(event.timestamp() != null ? event.timestamp() : LocalDateTime.now())
                .build();
        auditService.logAudit(record);
    }
}
