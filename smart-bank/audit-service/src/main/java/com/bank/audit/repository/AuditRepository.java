package com.bank.audit.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.bank.audit.document.AuditRecord;

@Repository
public interface AuditRepository extends MongoRepository<AuditRecord, String> {

    List<AuditRecord> findByCustomerIdOrderByTimestampDesc(Long customerId);

    List<AuditRecord> findAllByOrderByTimestampDesc();
}
