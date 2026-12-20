package com.bank.audit.service;

import java.util.List;

import com.bank.audit.document.AuditRecord;

public interface AuditService {

    void logAudit(AuditRecord record);

    List<AuditRecord> getCustomerLogs(Long customerId);

    List<AuditRecord> getAllLogs();
}
