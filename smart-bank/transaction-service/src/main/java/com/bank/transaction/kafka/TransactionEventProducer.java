package com.bank.transaction.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.bank.common.event.AuditLogEvent;
import com.bank.common.event.NotificationEvent;
import com.bank.common.event.TransactionCreatedEvent;

@Component
public class TransactionEventProducer {

    private static final Logger log = LoggerFactory.getLogger(TransactionEventProducer.class);

    public static final String TOPIC_TRANSACTION_COMPLETED = "transaction.completed";
    public static final String TOPIC_NOTIFICATION = "bank.notification";
    public static final String TOPIC_AUDIT_LOG = "bank.audit.log";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public TransactionEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishTransactionCompleted(TransactionCreatedEvent event) {
        log.info("Publishing TransactionCreatedEvent: ref={}", event.referenceNumber());
        try {
            kafkaTemplate.send(TOPIC_TRANSACTION_COMPLETED, event.referenceNumber(), event);
        } catch (Exception e) {
            log.warn("Kafka not reachable: {}", e.getMessage());
        }
    }

    public void publishNotification(NotificationEvent event) {
        try {
            kafkaTemplate.send(TOPIC_NOTIFICATION, String.valueOf(event.customerId()), event);
        } catch (Exception e) {
            log.warn("Kafka not reachable: {}", e.getMessage());
        }
    }

    public void publishAuditLog(AuditLogEvent event) {
        try {
            kafkaTemplate.send(TOPIC_AUDIT_LOG, event.entityId(), event);
        } catch (Exception e) {
            log.warn("Kafka not reachable: {}", e.getMessage());
        }
    }
}
