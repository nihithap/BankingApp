package com.bank.notification.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bank.account.dto.response.ApiResponse;
import com.bank.notification.document.NotificationLog;
import com.bank.notification.service.NotificationService;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<NotificationLog>>> getCustomerNotifications(@PathVariable Long customerId) {
        List<NotificationLog> list = notificationService.getCustomerNotifications(customerId);
        return ResponseEntity.ok(ApiResponse.success("Notifications fetched", list));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationLog>>> getAllNotifications() {
        List<NotificationLog> list = notificationService.getAllNotifications();
        return ResponseEntity.ok(ApiResponse.success("All notifications fetched", list));
    }
}
