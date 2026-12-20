package com.bank.notification.service;

import java.util.List;

import com.bank.notification.document.NotificationLog;

public interface NotificationService {

    void saveAndDispatch(NotificationLog log);

    List<NotificationLog> getCustomerNotifications(Long customerId);

    List<NotificationLog> getAllNotifications();
}
