package com.example.Task_Management.Service;

import com.example.Task_Management.Entity.Employee;
import com.example.Task_Management.Entity.EmployeeNotification;
import com.example.Task_Management.Repository.EmployeeNotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
@Service
public class EmployeeNotificationService {
    @Autowired
    private EmployeeNotificationRepository notificationRepository;
    public void createNotification(Employee employee,
                                   String message,
                                   String type) {
        EmployeeNotification notification = new EmployeeNotification();
        notification.setEmployee(employee);
        notification.setMessage(message);
        notification.setType(type);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setRead(false);
        notificationRepository.save(notification);

    }
}