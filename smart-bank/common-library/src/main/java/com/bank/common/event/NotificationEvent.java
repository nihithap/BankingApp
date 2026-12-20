package com.bank.common.event;

import java.time.LocalDateTime;

public record NotificationEvent(
    String notificationId,
    Long customerId,
    String recipientEmail,
    String recipientPhone,
    String title,
    String message,
    String type,
    LocalDateTime timestamp
) {}
