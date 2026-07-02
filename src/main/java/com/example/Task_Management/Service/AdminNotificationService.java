package com.example.Task_Management.Service;

import com.example.Task_Management.Entity.AdminNotification;
import com.example.Task_Management.Repository.AdminNotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AdminNotificationService {

    @Autowired
    private AdminNotificationRepository adminNotificationRepository;

    public void createNotification(String message,
                                   String type) {

        AdminNotification notification =
                new AdminNotification();

        notification.setMessage(message);
        notification.setType(type);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setRead(false);

        adminNotificationRepository.save(notification);
    }
}