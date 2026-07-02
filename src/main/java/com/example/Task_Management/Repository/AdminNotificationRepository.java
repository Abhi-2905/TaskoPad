package com.example.Task_Management.Repository;

import com.example.Task_Management.Entity.AdminNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdminNotificationRepository
        extends JpaRepository<AdminNotification, Integer> {

    List<AdminNotification> findAllByOrderByCreatedAtDesc();

    long countByIsReadFalse();

    List<AdminNotification> findByIsReadFalseOrderByCreatedAtDesc();

    List<AdminNotification> findByIsReadFalse();
}