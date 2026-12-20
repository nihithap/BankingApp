package com.bank.audit.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.bank.audit.document.AuditRecord;
import com.bank.audit.repository.AuditRepository;

@Service
public class AuditServiceImpl implements AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditServiceImpl.class);

    private final AuditRepository auditRepository;

    public AuditServiceImpl(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    @Override
    public void logAudit(AuditRecord record) {
        AuditRecord saved = auditRepository.save(record);
        log.info("Recorded Audit [{}]: Action={}, Entity={}/{}", saved.getId(), saved.getAction(), saved.getEntityType(), saved.getEntityId());
    }

    @Override
    public List<AuditRecord> getCustomerLogs(Long customerId) {
        return auditRepository.findByCustomerIdOrderByTimestampDesc(customerId);
    }

    @Override
    public List<AuditRecord> getAllLogs() {
        return auditRepository.findAllByOrderByTimestampDesc();
    }
}
