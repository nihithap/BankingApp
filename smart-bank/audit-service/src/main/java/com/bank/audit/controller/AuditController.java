package com.bank.audit.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bank.account.dto.response.ApiResponse;
import com.bank.audit.document.AuditRecord;
import com.bank.audit.service.AuditService;

@RestController
@RequestMapping("/api/v1/audit")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<AuditRecord>>> getCustomerLogs(@PathVariable Long customerId) {
        List<AuditRecord> logs = auditService.getCustomerLogs(customerId);
        return ResponseEntity.ok(ApiResponse.success("Customer audit logs retrieved", logs));
    }

    @GetMapping("/logs")
    public ResponseEntity<ApiResponse<List<AuditRecord>>> getAllLogs() {
        List<AuditRecord> logs = auditService.getAllLogs();
        return ResponseEntity.ok(ApiResponse.success("All audit logs retrieved", logs));
    }
}
