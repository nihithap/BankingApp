package com.bank.common.event;

import java.time.LocalDateTime;

public record AuditLogEvent(
    String auditId,
    String serviceName,
    String action,
    String entityType,
    String entityId,
    Long customerId,
    String status,
    String details,
    LocalDateTime timestamp
) {}
