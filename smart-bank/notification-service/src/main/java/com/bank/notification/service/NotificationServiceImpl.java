package com.bank.notification.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.bank.notification.document.NotificationLog;
import com.bank.notification.repository.NotificationRepository;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationRepository notificationRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void saveAndDispatch(NotificationLog notificationLog) {
        notificationLog.setStatus("SENT");
        NotificationLog saved = notificationRepository.save(notificationLog);
        log.info("Dispatched notification [{}]: To={}, Title={}", saved.getId(), saved.getRecipient(), saved.getTitle());
    }

    @Override
    public List<NotificationLog> getCustomerNotifications(Long customerId) {
        return notificationRepository.findByCustomerIdOrderByTimestampDesc(customerId);
    }

    @Override
    public List<NotificationLog> getAllNotifications() {
        return notificationRepository.findAllByOrderByTimestampDesc();
    }
}
