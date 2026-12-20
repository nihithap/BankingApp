package com.bank.notification.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.bank.notification.document.NotificationLog;

@Repository
public interface NotificationRepository extends MongoRepository<NotificationLog, String> {

    List<NotificationLog> findByCustomerIdOrderByTimestampDesc(Long customerId);

    List<NotificationLog> findAllByOrderByTimestampDesc();
}
