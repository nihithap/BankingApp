package com.bank.audit.document;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Document(collection = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditRecord {

    @Id
    private String id;

    private String serviceName;
    private String action;
    private String entityType;
    private String entityId;
    private Long customerId;
    private String status;
    private String details;
    private LocalDateTime timestamp;
}
