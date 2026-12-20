package com.bank.notification.kafka;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.bank.common.event.AccountCreatedEvent;
import com.bank.common.event.NotificationEvent;
import com.bank.common.event.TransactionCreatedEvent;
import com.bank.notification.document.NotificationLog;
import com.bank.notification.service.NotificationService;

@Component
public class NotificationKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationKafkaConsumer.class);

    private final NotificationService notificationService;

    public NotificationKafkaConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "bank.notification", groupId = "notification-group")
    public void consumeNotificationEvent(NotificationEvent event) {
        log.info("Received NotificationEvent: {}", event.title());
        NotificationLog notificationLog = NotificationLog.builder()
                .customerId(event.customerId())
                .recipient(event.recipientEmail() != null ? event.recipientEmail() : event.recipientPhone())
                .title(event.title())
                .message(event.message())
                .channel(event.type())
                .timestamp(event.timestamp() != null ? event.timestamp() : LocalDateTime.now())
                .build();
        notificationService.saveAndDispatch(notificationLog);
    }

    @KafkaListener(topics = "account.created", groupId = "notification-account-group")
    public void consumeAccountCreatedEvent(AccountCreatedEvent event) {
        log.info("Received AccountCreatedEvent for account: {}", event.accountNumber());
        NotificationLog notificationLog = NotificationLog.builder()
                .customerId(event.customerId())
                .recipient("customer" + event.customerId() + "@smartbank.com")
                .title("Welcome to Smart Bank!")
                .message("Your new " + event.accountType() + " account " + event.accountNumber() + " is active.")
                .channel("EMAIL")
                .timestamp(LocalDateTime.now())
                .build();
        notificationService.saveAndDispatch(notificationLog);
    }

    @KafkaListener(topics = "transaction.completed", groupId = "notification-txn-group")
    public void consumeTransactionCompletedEvent(TransactionCreatedEvent event) {
        log.info("Received TransactionCreatedEvent: ref={}", event.referenceNumber());
        NotificationLog notificationLog = NotificationLog.builder()
                .customerId(event.customerId())
                .recipient("customer" + event.customerId() + "@smartbank.com")
                .title("Transaction Success: " + event.type())
                .message(event.type() + " of $" + event.amount() + " with ref " + event.referenceNumber() + " completed.")
                .channel("SMS_EMAIL")
                .timestamp(LocalDateTime.now())
                .build();
        notificationService.saveAndDispatch(notificationLog);
    }
}
