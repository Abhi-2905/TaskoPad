package com.example.Task_Management.Repository;

import com.example.Task_Management.Entity.Employee;
import com.example.Task_Management.Entity.EmployeeNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeNotificationRepository extends JpaRepository<EmployeeNotification, Integer> {

    List<EmployeeNotification> findByTypeOrderByCreatedAtDesc(String type);
    List<EmployeeNotification> findByEmployeeOrderByCreatedAtDesc(Employee employee);
    boolean existsByEmployeeAndMessage(Employee employee,
                                       String message);

    long countByEmployeeAndIsReadFalse(Employee employee);
    List<EmployeeNotification> findByEmployeeAndIsReadFalse(Employee employee);

    List<EmployeeNotification> findByEmployeeAndIsReadFalseOrderByCreatedAtDesc(Employee employee);
}