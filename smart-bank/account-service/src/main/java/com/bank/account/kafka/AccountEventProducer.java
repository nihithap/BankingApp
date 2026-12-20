package com.bank.account.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.bank.common.event.AccountCreatedEvent;
import com.bank.common.event.AuditLogEvent;
import com.bank.common.event.BalanceUpdatedEvent;

@Component
public class AccountEventProducer {

    private static final Logger log = LoggerFactory.getLogger(AccountEventProducer.class);

    public static final String TOPIC_ACCOUNT_CREATED = "account.created";
    public static final String TOPIC_BALANCE_UPDATED = "account.balance.updated";
    public static final String TOPIC_AUDIT_LOG = "bank.audit.log";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public AccountEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishAccountCreated(AccountCreatedEvent event) {
        log.info("Publishing AccountCreatedEvent for account: {}", event.accountNumber());
        try {
            kafkaTemplate.send(TOPIC_ACCOUNT_CREATED, event.accountNumber(), event);
        } catch (Exception e) {
            log.warn("Kafka not reachable or failed to send AccountCreatedEvent: {}", e.getMessage());
        }
    }

    public void publishBalanceUpdated(BalanceUpdatedEvent event) {
        log.info("Publishing BalanceUpdatedEvent for account: {}", event.accountNumber());
        try {
            kafkaTemplate.send(TOPIC_BALANCE_UPDATED, event.accountNumber(), event);
        } catch (Exception e) {
            log.warn("Kafka not reachable or failed to send BalanceUpdatedEvent: {}", e.getMessage());
        }
    }

    public void publishAuditLog(AuditLogEvent event) {
        try {
            kafkaTemplate.send(TOPIC_AUDIT_LOG, event.entityId(), event);
        } catch (Exception e) {
            log.warn("Kafka not reachable or failed to send AuditLogEvent: {}", e.getMessage());
        }
    }
}
